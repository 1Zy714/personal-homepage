<script setup lang="ts">
import { ref, computed } from 'vue'
import { convertTimestamp, convertDocument, extractExcel, executeSql } from '../api'
import type { TimestampResponse, ExcelExtractResponse, SqlExecuteResponse, SqlStatementResult } from '../types'

// ---- Tab 切换 ----
const activeTab = ref<'timestamp' | 'convert' | 'excel' | 'sql'>('timestamp')

// ============ 时间戳转换 ============
const tsValue = ref('')
const tsType = ref<'timestamp_to_date' | 'date_to_timestamp'>('timestamp_to_date')
const tsFormat = ref('')
const tsDatePicker = ref('') // 日期选择器绑定的值 (datetime-local 格式)
const tsResult = ref<TimestampResponse | null>(null)
const tsLoading = ref(false)
const tsError = ref('')

// 当日期选择器值变化时，自动格式化为后端接受的格式并提交
function onDatePickerChange() {
  if (!tsDatePicker.value) return
  // datetime-local 输出格式: "2026-07-06T21:30"
  // 后端需要: "2026-07-06 21:30"
  tsValue.value = tsDatePicker.value.replace('T', ' ')
  handleTimestamp()
}

// 当文本输入框获得焦点时，清空日期选择器
function onTsInputFocus() {
  tsDatePicker.value = ''
}

async function handleTimestamp() {
  if (!tsValue.value.trim()) return
  tsLoading.value = true
  tsError.value = ''
  tsResult.value = null
  try {
    const res = await convertTimestamp({
      value: tsValue.value,
      type: tsType.value,
      format: tsFormat.value || undefined,
    })
    tsResult.value = res.data.data
  } catch (e: any) {
    tsError.value = e.response?.data?.message || e.message || '转换失败'
  } finally {
    tsLoading.value = false
  }
}

function copyTsResult() {
  if (!tsResult.value) return
  const text = [
    `原始值: ${tsResult.value.originalValue}`,
    `单位: ${tsResult.value.unit === 'second' ? '秒' : tsResult.value.unit === 'millisecond' ? '毫秒' : tsResult.value.unit}`,
    `日期: ${tsResult.value.date}`,
    `ISO: ${tsResult.value.iso}`,
    `毫秒: ${tsResult.value.timestampMs}`,
    `秒: ${tsResult.value.timestampSec}`,
  ].join('\n')
  navigator.clipboard.writeText(text)
}

// ============ 文档转换 ============
const convertFile = ref<File | null>(null)
const targetFormat = ref('docx')
const convertLoading = ref(false)
const convertError = ref('')

function onConvertFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  if (input.files?.length) convertFile.value = input.files[0]
}

async function handleConvert() {
  if (!convertFile.value) return
  convertLoading.value = true
  convertError.value = ''
  try {
    const res = await convertDocument(convertFile.value, targetFormat.value)
    const blob = new Blob([res.data], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    const ext = targetFormat.value
    a.download = convertFile.value.name.replace(/\.md$/i, '') + '.' + ext
    a.click()
    URL.revokeObjectURL(url)
  } catch (e: any) {
    convertError.value = e.response?.data?.message || e.message || '转换失败'
  } finally {
    convertLoading.value = false
  }
}

// ============ Excel 提取 ============
const excelFile = ref<File | null>(null)
const includeCols = ref('A,B,C')
const rowRange = ref('')
const formatTemplate = ref('{{A}}\t{{B}}\t{{C}}')
const excelResult = ref<ExcelExtractResponse | null>(null)
const excelLoading = ref(false)
const excelError = ref('')

function onExcelFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  if (input.files?.length) excelFile.value = input.files[0]
}

async function handleExtract() {
  if (!excelFile.value) return
  excelLoading.value = true
  excelError.value = ''
  excelResult.value = null
  try {
    const res = await extractExcel(
      excelFile.value,
      includeCols.value,
      rowRange.value || undefined,
      formatTemplate.value || undefined,
    )
    excelResult.value = res.data.data
  } catch (e: any) {
    excelError.value = e.response?.data?.message || e.message || '提取失败'
  } finally {
    excelLoading.value = false
  }
}

function copyExcelResult() {
  if (!excelResult.value?.result) return
  navigator.clipboard.writeText(excelResult.value.result.join('\n'))
}

// ============ SQL 执行 ============
const token = localStorage.getItem('token')
const isLoggedIn = computed(() => !!token)
const loginUrl = computed(() => `/auth?redirect=${encodeURIComponent(window.location.pathname)}`)

const sqlInput = ref('')
const sqlParams = ref<Record<string, string>>({})
const paramKeys = ref<string[]>([])
const sqlResult = ref<SqlExecuteResponse | null>(null)
const sqlLoading = ref(false)
const sqlError = ref('')

/** 第一步：分析 SQL */
async function handleAnalyze() {
  if (!sqlInput.value.trim()) return
  sqlLoading.value = true
  sqlError.value = ''
  sqlResult.value = null
  paramKeys.value = []
  sqlParams.value = {}
  try {
    const res = await executeSql({ sql: sqlInput.value })
    const data = res.data.data
    sqlResult.value = data
    if (data.params?.length) {
      paramKeys.value = data.params.map(p => p.name)
      data.params.forEach(p => { sqlParams.value[p.name] = '' })
    }
  } catch (e: any) {
    if (e.response?.status === 403) {
      sqlError.value = '🔒 未登录或登录已过期，请先登录后再执行 SQL'
    } else {
      sqlError.value = e.response?.data?.message || e.message || 'SQL 执行失败'
    }
  } finally {
    sqlLoading.value = false
  }
}

/** 第二步：带参数执行 */
async function handleExecute() {
  if (!sqlInput.value.trim()) return
  sqlLoading.value = true
  sqlError.value = ''
  try {
    const params: Record<string, string> = {}
    paramKeys.value.forEach(k => {
      if (sqlParams.value[k]) params[k] = sqlParams.value[k]
    })
    const res = await executeSql({
      sql: sqlInput.value,
      params: Object.keys(params).length ? params : undefined,
    })
    sqlResult.value = res.data.data
  } catch (e: any) {
    if (e.response?.status === 403) {
      sqlError.value = '🔒 未登录或登录已过期，请先登录后再执行 SQL'
    } else {
      sqlError.value = e.response?.data?.message || e.message || 'SQL 执行失败'
    }
  } finally {
    sqlLoading.value = false
  }
}

/** 结果折叠状态 */
const expandedResults = ref(new Set<number>())
function toggleResult(idx: number) {
  if (expandedResults.value.has(idx)) expandedResults.value.delete(idx)
  else expandedResults.value.add(idx)
}

/** 复制 SQL 执行结果为 JSON */
function copySqlResult() {
  if (!sqlResult.value) return
  navigator.clipboard.writeText(JSON.stringify(sqlResult.value.results, null, 2))
}

/** 格式化结果值 */
function formatCell(val: any): string {
  if (val === null) return 'NULL'
  if (val === undefined) return ''
  return String(val)
}
</script>

<template>
  <div class="tools-page">
    <h1>工具</h1>
    <p class="subtitle">日常开发辅助工具</p>

    <!-- Tab 导航 -->
    <div class="tabs">
      <button :class="['tab', { active: activeTab === 'timestamp' }]" @click="activeTab = 'timestamp'">⏱ 时间戳转换</button>
      <button :class="['tab', { active: activeTab === 'convert' }]" @click="activeTab = 'convert'">📄 文档转换</button>
      <button :class="['tab', { active: activeTab === 'excel' }]" @click="activeTab = 'excel'">📊 Excel 提取</button>
      <button :class="['tab', { active: activeTab === 'sql' }]" @click="activeTab = 'sql'">🗄️ SQL 执行</button>
    </div>

    <!-- ======== 时间戳转换 ======== -->
    <div v-if="activeTab === 'timestamp'" class="tool-panel">
      <div class="form-group">
        <label>转换方向</label>
        <select v-model="tsType" class="input">
          <option value="timestamp_to_date">时间戳 → 日期</option>
          <option value="date_to_timestamp">日期 → 时间戳</option>
        </select>
      </div>

      <!-- 日期 → 时间戳：显示日期选择器 -->
      <div v-if="tsType === 'date_to_timestamp'" class="form-group">
        <label>选择日期时间</label>
        <input type="datetime-local" v-model="tsDatePicker" @change="onDatePickerChange" class="input" />
        <span class="hint">选择后自动转换</span>
      </div>

      <!-- 时间戳 → 日期：显示文本输入框 -->
      <div v-if="tsType === 'timestamp_to_date'" class="form-group">
        <label>输入时间戳</label>
        <input v-model="tsValue" @focus="onTsInputFocus" placeholder="时间戳（秒或毫秒）" class="input" />
      </div>

      <div class="form-group">
        <label>输出格式（可选）</label>
        <input v-model="tsFormat" placeholder="默认 yyyy-MM-dd HH:mm:ss，如 yyyy/MM/dd、MM-dd HH:mm" class="input" />
      </div>
      <button class="btn" :disabled="tsLoading || !tsValue.trim()" @click="handleTimestamp">
        {{ tsLoading ? '转换中...' : '转换' }}
      </button>

      <div v-if="tsError" class="error">{{ tsError }}</div>

      <div v-if="tsResult" class="result-card">
        <div class="result-row"><span class="label">原始值：</span><code>{{ tsResult.originalValue }}</code></div>
        <div class="result-row"><span class="label">单位：</span>{{ tsResult.unit === 'second' ? '秒' : tsResult.unit === 'millisecond' ? '毫秒' : tsResult.unit }}</div>
        <div class="result-row"><span class="label">日期：</span><code>{{ tsResult.date }}</code></div>
        <div class="result-row"><span class="label">ISO：</span><code>{{ tsResult.iso }}</code></div>
        <div class="result-row"><span class="label">毫秒：</span><code>{{ tsResult.timestampMs }}</code></div>
        <div class="result-row"><span class="label">秒：</span><code>{{ tsResult.timestampSec }}</code></div>
        <button class="btn small" @click="copyTsResult">📋 复制结果</button>
      </div>
    </div>

    <!-- ======== 文档转换 ======== -->
    <div v-if="activeTab === 'convert'" class="tool-panel">
      <div class="form-group">
        <label>选择 Markdown 文件</label>
        <input type="file" accept=".md" @change="onConvertFileChange" class="input" />
      </div>
      <div v-if="convertFile" class="file-info">已选择：{{ convertFile.name }} ({{ (convertFile.size / 1024).toFixed(1) }} KB)</div>
      <div class="form-group">
        <label>目标格式</label>
        <select v-model="targetFormat" class="input">
          <option value="docx">Word (.docx)</option>
          <option value="pdf">PDF (.pdf)</option>
          <option value="pptx">PPT (.pptx)</option>
        </select>
      </div>
      <button class="btn" :disabled="convertLoading || !convertFile" @click="handleConvert">
        {{ convertLoading ? '转换中...' : '转换并下载' }}
      </button>
      <div v-if="convertError" class="error">{{ convertError }}</div>
    </div>

    <!-- ======== Excel 提取 ======== -->
    <div v-if="activeTab === 'excel'" class="tool-panel">
      <div class="form-group">
        <label>选择 Excel 文件 (.xlsx)</label>
        <input type="file" accept=".xlsx,.xls" @change="onExcelFileChange" class="input" />
      </div>
      <div v-if="excelFile" class="file-info">已选择：{{ excelFile.name }} ({{ (excelFile.size / 1024).toFixed(1) }} KB)</div>
      <div class="form-group">
        <label>提取列（逗号分隔）</label>
        <input v-model="includeCols" placeholder="A,B,C" class="input" />
      </div>
      <div class="form-group">
        <label>行范围（可选）</label>
        <input v-model="rowRange" placeholder="例如：2-100（留空则全部）" class="input" />
      </div>
      <div class="form-group">
        <label>输出模板（可选）</label>
        <input v-model="formatTemplate" placeholder="例如：{{A}}-{{B}}: {{C}}" class="input" />
        <span class="hint">用 &#123;&#123;列字母&#125;&#125; 占位，如 &#123;&#123;A&#125;&#125;、&#123;&#123;B&#125;&#125;</span>
      </div>
      <button class="btn" :disabled="excelLoading || !excelFile" @click="handleExtract">
        {{ excelLoading ? '提取中...' : '提取' }}
      </button>

      <div v-if="excelError" class="error">{{ excelError }}</div>

      <div v-if="excelResult" class="result-card">
        <div class="result-row"><span class="label">提取行数：</span>{{ excelResult.rows }}</div>
        <div class="result-row"><span class="label">列：</span>{{ excelResult.columns?.join(', ') }}</div>
        <div v-if="excelResult.raw?.length" class="raw-table">
          <table>
            <tr v-for="(row, ri) in excelResult.raw.slice(0, 5)" :key="ri">
              <td v-for="(cell, ci) in row" :key="ci">{{ cell }}</td>
            </tr>
          </table>
          <div v-if="excelResult.raw.length > 5" class="hint">仅显示前 5 行</div>
        </div>
        <div v-if="excelResult.result?.length" class="result-block">
          <pre>{{ excelResult.result.slice(0, 20).join('\n') }}</pre>
          <div v-if="excelResult.result.length > 20" class="hint">仅显示前 20 条</div>
        </div>
        <button class="btn small" @click="copyExcelResult">📋 复制结果</button>
      </div>
    </div>

    <!-- ======== SQL 执行 ======== -->
    <div v-if="activeTab === 'sql'" class="tool-panel">
      <!-- 未登录提示 -->
      <div v-if="!isLoggedIn" class="notice warn">
        🔒 <strong>需要登录</strong> — SQL 执行涉及数据库操作，请先 <a :href="loginUrl" class="login-link">登录</a> 后使用。
        <span class="hint" style="display:inline;margin-left:0.5rem">（登录后可查看和执行 SQL）</span>
      </div>

      <div class="form-group">
        <label>SQL 语句（支持多段，以 ; 分隔）</label>
        <textarea v-model="sqlInput" rows="8" class="input textarea" placeholder="-- 查询用户&#10;SELECT * FROM user WHERE id = ${id};&#10;&#10;-- 统计数量&#10;SELECT count(*) as cnt FROM user WHERE status = ${status};" :disabled="!isLoggedIn || sqlLoading"></textarea>
        <span class="hint">使用 <code v-pre>${paramName}</code> 定义占位符，执行前会提示输入参数值</span>
      </div>

      <!-- 参数输入 -->
      <div v-if="paramKeys.length && !sqlResult?.results?.some(r => r.executedSql)" class="params-section">
        <div class="form-group" v-for="key in paramKeys" :key="key">
          <label>参数：<code v-pre>${{ '{' + key + '}' }}</code></label>
          <input v-model="sqlParams[key]" :placeholder="'输入 ' + key + ' 的值'" class="input" :disabled="sqlLoading" />
        </div>
        <button class="btn" :disabled="!isLoggedIn || sqlLoading || !sqlInput.trim()" @click="handleExecute">
          {{ !isLoggedIn ? '🔒 请先登录' : sqlLoading ? '执行中...' : '🚀 执行 SQL' }}
        </button>
      </div>

      <!-- 分析 / 执行按钮（没有参数时直接执行，有参数时先分析） -->
      <div v-if="!paramKeys.length || sqlResult?.results?.some(r => r.executedSql)">
        <button v-if="!paramKeys.length" class="btn" :disabled="!isLoggedIn || sqlLoading || !sqlInput.trim()" @click="handleAnalyze">
          {{ !isLoggedIn ? '🔒 请先登录' : sqlLoading ? '处理中...' : (paramKeys.length ? '🔄 重新分析' : '🔍 分析并执行') }}
        </button>
      </div>

      <div v-if="sqlError" class="error">{{ sqlError }}</div>

      <!-- 结果展示 -->
      <div v-if="sqlResult" class="result-area">
        <div class="result-meta">
          共 {{ sqlResult.statementCount }} 段 SQL
          <span v-if="sqlResult.params?.length" class="badge">需 {{ sqlResult.params.length }} 个参数</span>
        </div>

        <div v-for="(r, idx) in sqlResult.results" :key="idx" class="sql-result-item">
          <div class="result-header" @click="toggleResult(idx)">
            <span class="result-idx">#{{ idx + 1 }}</span>
            <span class="result-duration" v-if="r.durationMs > 0">{{ r.durationMs }}ms</span>
            <span class="result-type" v-if="r.query">SELECT</span>
            <span class="result-type else" v-else-if="r.affectedRows >= 0">DML ({{ r.affectedRows }} rows)</span>
            <span class="result-type err" v-if="r.error">ERROR</span>
            <span class="toggle-icon">{{ expandedResults.has(idx) ? '▶' : '▼' }}</span>
          </div>

          <div v-if="!expandedResults.has(idx)" class="result-body">
            <!-- 注释 -->
            <div v-if="r.comment" class="sql-comment">-- {{ r.comment }}</div>

            <!-- 原始 SQL -->
            <div class="sql-label">原始 SQL：</div>
            <pre class="sql-block">{{ r.originalSql }}</pre>

            <!-- 执行 SQL -->
            <div v-if="r.executedSql" class="sql-label">执行 SQL：</div>
            <pre v-if="r.executedSql" class="sql-block executed">{{ r.executedSql }}</pre>

            <!-- 未解析占位符 -->
            <div v-if="r.hasUnresolvedParams && r.unresolvedParams?.length" class="notice warn">
              ⚠️ 存在未替换的占位符：{{ r.unresolvedParams.join(', ') }}
            </div>

            <!-- 错误 -->
            <div v-if="r.error" class="error">{{ r.error }}</div>

            <!-- 查询结果 -->
            <div v-if="r.query && r.columns?.length" class="table-wrap">
              <div class="table-info">{{ r.rows?.length || 0 }} 行
                <span v-if="r.rows?.length >= 1000" class="hint">（最多显示 1000 行）</span>
              </div>
              <table class="sql-table">
                <thead>
                  <tr>
                    <th class="row-num">#</th>
                    <th v-for="col in r.columns" :key="col">{{ col }}</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, ri) in r.rows" :key="ri">
                    <td class="row-num">{{ ri + 1 }}</td>
                    <td v-for="col in r.columns" :key="col">{{ formatCell(row[col]) }}</td>
                  </tr>
                  <tr v-if="!r.rows?.length">
                    <td :colspan="(r.columns?.length || 1) + 1" class="empty-row">无匹配数据</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- DML 结果 -->
            <div v-if="!r.query && !r.error && r.affectedRows >= 0" class="dml-result">
              影响行数：<strong>{{ r.affectedRows }}</strong>
            </div>
          </div>
        </div>

        <!-- 带参数执行的复制结果 -->
        <button v-if="sqlResult.results?.length" class="btn small" @click="copySqlResult">📋 复制结果 JSON</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.tools-page {
  max-width: 800px;
  margin: 0 auto;
}

h1 { color: #2c3e50; margin-bottom: 0.3rem; }
.subtitle { color: #777; margin-bottom: 1.5rem; font-size: 0.95rem; }

/* Tabs */
.tabs {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  border-bottom: 2px solid #eee;
  padding-bottom: 0;
}
.tab {
  padding: 0.6rem 1.2rem;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 0.95rem;
  color: #666;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: all 0.2s;
}
.tab:hover { color: #3498db; }
.tab.active {
  color: #3498db;
  border-bottom-color: #3498db;
  font-weight: 600;
}

.tool-panel {
  background: #fff;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.form-group { margin-bottom: 1rem; }
.form-group label {
  display: block;
  margin-bottom: 0.3rem;
  font-size: 0.9rem;
  color: #555;
  font-weight: 500;
}
.input {
  width: 100%;
  padding: 0.6rem 0.8rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 0.9rem;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}
.input:focus { border-color: #3498db; }
.hint {
  display: block;
  font-size: 0.8rem;
  color: #999;
  margin-top: 0.2rem;
}

.btn {
  background: #3498db;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 0.6rem 1.5rem;
  font-size: 0.9rem;
  cursor: pointer;
  transition: background 0.2s;
}
.btn:hover:not(:disabled) { background: #2980b9; }
.btn:disabled { opacity: 0.5; cursor: not-allowed; }
.btn.small { padding: 0.4rem 1rem; font-size: 0.85rem; margin-top: 0.5rem; }

.error {
  color: #e74c3c;
  background: #fdf0ef;
  padding: 0.5rem 0.8rem;
  border-radius: 6px;
  margin-top: 0.8rem;
  font-size: 0.9rem;
}

.result-card {
  margin-top: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}
.result-row {
  margin-bottom: 0.4rem;
  font-size: 0.9rem;
}
.result-row .label {
  color: #555;
  font-weight: 500;
  display: inline-block;
  min-width: 60px;
}
.result-row code {
  background: #e9ecef;
  padding: 0.1rem 0.4rem;
  border-radius: 3px;
  font-size: 0.85rem;
}

.file-info {
  font-size: 0.85rem;
  color: #666;
  margin-bottom: 0.8rem;
}

.raw-table {
  margin: 0.5rem 0;
  overflow-x: auto;
}
.raw-table table {
  border-collapse: collapse;
  font-size: 0.8rem;
  width: 100%;
}
.raw-table td {
  border: 1px solid #dee2e6;
  padding: 0.3rem 0.5rem;
  white-space: nowrap;
}
.result-block {
  margin: 0.5rem 0;
}
.result-block pre {
  background: #e9ecef;
  padding: 0.5rem 0.8rem;
  border-radius: 6px;
  font-size: 0.8rem;
  max-height: 300px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

/* ---- SQL 执行 ---- */
.textarea {
  resize: vertical;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.85rem;
  line-height: 1.5;
}
.params-section {
  background: #f0f7ff;
  border: 1px solid #d0e3f7;
  border-radius: 8px;
  padding: 1rem;
  margin: 0.5rem 0;
}
.notice {
  padding: 0.5rem 0.8rem;
  border-radius: 6px;
  margin-bottom: 0.8rem;
  font-size: 0.9rem;
}
.notice.warn {
  background: #fff8e1;
  color: #8d6e00;
  border: 1px solid #ffe082;
}
.login-link {
  color: #e65100;
  font-weight: 600;
  text-decoration: underline;
}
.login-link:hover {
  color: #bf360c;
}
.result-area {
  margin-top: 1rem;
}
.result-meta {
  font-size: 0.9rem;
  color: #555;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.badge {
  display: inline-block;
  background: #e3f2fd;
  color: #1565c0;
  font-size: 0.75rem;
  padding: 0.15rem 0.5rem;
  border-radius: 10px;
}
.sql-result-item {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 0.5rem;
  overflow: hidden;
}
.result-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 0.8rem;
  background: #f5f5f5;
  cursor: pointer;
  user-select: none;
  font-size: 0.85rem;
}
.result-header:hover { background: #eee; }
.result-idx {
  font-weight: 600;
  color: #2c3e50;
  min-width: 2rem;
}
.result-duration {
  color: #888;
  font-size: 0.8rem;
}
.result-type {
  font-size: 0.7rem;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  background: #e3f2fd;
  color: #1565c0;
  font-weight: 600;
}
.result-type.else {
  background: #e8f5e9;
  color: #2e7d32;
}
.result-type.err {
  background: #fce4ec;
  color: #c62828;
}
.toggle-icon {
  margin-left: auto;
  color: #999;
  font-size: 0.75rem;
}
.result-body {
  padding: 0.8rem;
}
.sql-comment {
  color: #6a9955;
  font-size: 0.85rem;
  font-family: 'Consolas', monospace;
  margin-bottom: 0.5rem;
}
.sql-label {
  font-size: 0.8rem;
  color: #888;
  margin-top: 0.3rem;
  margin-bottom: 0.2rem;
}
.sql-block {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 0.5rem 0.8rem;
  border-radius: 6px;
  font-size: 0.8rem;
  white-space: pre-wrap;
  word-break: break-all;
  overflow-x: auto;
  margin: 0 0 0.5rem 0;
  max-height: 200px;
  overflow-y: auto;
}
.sql-block.executed {
  background: #f0f7ff;
  color: #1a1a1a;
  border: 1px solid #c8e1ff;
}
.table-wrap {
  margin: 0.5rem 0;
  overflow-x: auto;
}
.table-info {
  font-size: 0.8rem;
  color: #888;
  margin-bottom: 0.3rem;
}
.sql-table {
  border-collapse: collapse;
  font-size: 0.8rem;
  width: 100%;
}
.sql-table th {
  background: #f5f5f5;
  border: 1px solid #dee2e6;
  padding: 0.3rem 0.5rem;
  white-space: nowrap;
  text-align: left;
  font-weight: 600;
  color: #333;
  position: sticky;
  top: 0;
}
.sql-table td {
  border: 1px solid #dee2e6;
  padding: 0.25rem 0.5rem;
  white-space: nowrap;
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
}
.row-num {
  color: #999;
  width: 2rem;
  min-width: 2rem;
  text-align: center;
  font-size: 0.75rem;
}
.empty-row {
  text-align: center;
  color: #aaa;
  padding: 1rem !important;
}
.dml-result {
  padding: 0.5rem;
  background: #f0fdf0;
  border: 1px solid #c8e6c9;
  border-radius: 6px;
  font-size: 0.85rem;
}
</style>
