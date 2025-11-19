## 前置准备
- 确认本地路径：`d:\Java项目\zhinenglajifenleizhushousheji`（项目根目录）
- 选择远程仓库地址：示例使用 `https://github.com/<你的账号>/<你的仓库>.git`（或SSH地址）。如未创建，请先在Git托管平台新建空仓库。
- 检查敏感信息：不要提交数据库密码、访问密钥等（例如 `application.yml` 中的账号/密码），若需要，先改为示例值或使用环境变量。

## 建议的 .gitignore（创建后再提交）
- Java/Spring：
  - `target/`
  - `*.log`
  - `.idea/`, `.vscode/`
  - `application-local.yml`, `.env`
- 前端（Vite/Vue）：
  - `frontend/garbage-sort/node_modules/`
  - `frontend/garbage-sort/dist/`
  - `frontend/garbage-sort/.env*`
- 通用：
  - `*.tmp`, `*.swp`, `Thumbs.db`, `.DS_Store`

## 初始化与推送（PowerShell命令）
1) 初始化仓库并设置用户信息（如未设置）：
- `git init`
- `git config user.name "你的名字"`
- `git config user.email "你的邮箱"`

2) 添加 .gitignore（建议先创建后再执行以下命令）：
- `git add .gitignore`

3) 首次提交：
- `git add -A`
- `git commit -m "Initial commit: project import"`

4) 关联远程并推送主分支：
- `git branch -M main`
- `git remote add origin https://github.com/<你的账号>/<你的仓库>.git`
- `git push -u origin main`

## 可选增强
- 如含大文件（模型/图片等），建议使用Git LFS：
  - `git lfs install`
  - `git lfs track "*.bin" "*.model" "*.png"`
  - 将新增的`.gitattributes`提交后再推送。
- Windows凭证管理：若需要保存凭证，执行一次推送后按提示登录或配置令牌。

## 验证
- `git status`（工作区干净）
- `git log -n 3`（查看提交）
- 打开远程仓库页面，确认文件已在主分支 `main` 上。

## 注意
- 若远程仓库已有历史并不为空，`git push -u origin main` 可能被拒绝；此时应先 `git pull --rebase origin main` 或在远程新建空仓库。
- 如果需要拆分提交（例如先后端再前端），可以分两次：先提交后端目录，再提交前端目录，有助于审阅。