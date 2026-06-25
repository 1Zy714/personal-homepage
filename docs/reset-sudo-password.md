# WSL2 重置 sudo 密码 & 修复 sudoers 文件

## 当前状态

已确认：`wsl -u root` 成功进入了 root 环境（提示符以 `#` 结尾），但当前目录在 Windows 挂载点 `/mnt/host/c/` 下。

## 修复步骤（在 root 终端中逐条执行）

您当前的终端提示符是：`DESKTOP-QOFCCKB:/mnt/host/c/Users/12451#`

请在该终端中逐条输入以下命令：

### 第 1 步：切换到 Linux 根目录
```bash
cd /
```
提示符会变成：`DESKTOP-QOFCCKB:/#`

### 第 2 步：修复 sudoers 文件（删除第58行错误配置）
```bash
sed -i '58d' /etc/sudoers
```
> 如果提示 `Permission denied`，先执行：
> ```bash
> chmod 640 /etc/sudoers && sed -i '58d' /etc/sudoers
> ```

### 第 3 步：验证修复结果
```bash
cat /etc/sudoers | grep -n "spoto"
```
应该无任何输出（表示那一行已删除）

### 第 4 步：重置 lzy959 的密码
```bash
passwd lzy959
```
执行后：
1. 提示 `New password:` → 输入新密码（例如 `123456`），**直接敲键盘，屏幕不会显示字符**，输完后回车
2. 提示 `Retype new password:` → 再次输入相同密码后回车
3. 显示 `passwd: password updated successfully` 即成功

### 第 5 步：退出 root 环境
```bash
exit
```

### 第 6 步：验证 sudo 是否正常
回到 VS Code 终端后执行：
```bash
sudo echo "sudo works!"
```
此时会提示输入密码，输入刚刚设置的新密码即可。

---

## 如果执行失败的处理

| 错误信息 | 原因 | 解决方法 |
|---------|------|---------|
| `sed: cannot rename /etc/sudoers: Permission denied` | 文件只读 | 先执行 `chmod 640 /etc/sudoers` |
| `passwd: Authentication token lock busy` | 重试太快 | 等几秒再试 |
| `passwd: password unchanged` | 两次输入不一致 | 重新执行 `passwd lzy959` |

---

## 常见问题

- **为什么输入命令后终端不显示字符？** — Linux 密码输入默认是隐藏的，这是安全机制，正常输入后回车即可
- **为什么找不到 /etc 目录？** — 因为进入了 Windows 路径，执行 `cd /` 即可回到 Linux 根目录