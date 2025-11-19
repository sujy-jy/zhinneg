## 目标
- 在 `d:\Java项目\zhinenglajifenleizhushousheji` 初始化 Git 仓库，首提交并推送到远程：`https://gitee.com/tax-jin-ye/zhinenglijifenleizhushousheji.git`

## 步骤（PowerShell）
- 切到项目根目录：
  - `cd d:\Java项目\zhinenglajifenleizhushousheji`
- 初始化与用户信息（如未设置）：
  - `git init`
  - `git config user.name "你的名字"`
  - `git config user.email "你的邮箱"`
- 创建 `.gitignore`（建议内容如下），并保存到项目根：
```
# Java/Spring
/target/
*.log
/.idea/
/.vscode/
application-local.yml
.env

# Frontend (Vite/Vue)
/frontend/garbage-sort/node_modules/
/frontend/garbage-sort/dist/
/frontend/garbage-sort/.env*

# General
*.tmp
*.swp
Thumbs.db
.DS_Store
```
- 首次提交：
  - `git add -A`
  - `git commit -m "Initial commit: project import"`
- 设置分支与远程：
  - `git branch -M main`
  - `git remote add origin https://gitee.com/tax-jin-ye/zhinenglijifenleizhushousheji.git`
- 推送到远程：
  - `git push -u origin main`

## 可选（大文件管理）
- 如果有模型或大图片，使用 Git LFS：
  - `git lfs install`
  - `git lfs track "*.png" "*.jpg" "*.bin" "*.model"`
  - `git add .gitattributes && git commit -m "chore: add LFS tracking" && git push`

## 验证
- `git status`（应显示工作区干净）
- `git log -n 3`（可见你的首提交）
- 打开 Gitee 仓库页面，确认 `main` 分支已有所有文件

## 注意
- 若远程默认分支为 `master`，你也可以将本地分支保留为 `master` 并推送：将 `git branch -M main` 改为 `git branch -M master`，并推送到 `master`。
- 请避免提交敏感信息（如 `application.yml` 的数据库账号密码）；必要时改为示例值或通过环境变量/本地未提交的配置文件管理。