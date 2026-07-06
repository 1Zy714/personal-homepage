<script setup lang="ts">
import { ref } from 'vue'
import { convertTimestamp, convertDocument, extractExcel } from '../api'
import type { TimestampResponse, ExcelExtractResponse } from '../types'

// ---- Tab 切换 ----
const activeTab = ref<'timestamp' | 'convert' | 'excel'>('timestamp')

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
</style>
