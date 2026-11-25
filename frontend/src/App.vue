<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
}
.el-table .el-table__header th {
  min-width: auto !important;
}

/* ===== 全局多巴胺风格：ElMessageBox 确认弹窗 ===== */
.el-message-box {
  border-radius: 20px !important;
  border: 3px solid #FFF0F3 !important;
  padding: 28px 24px 20px !important;
  box-shadow: 0 16px 48px rgba(252, 96, 118, 0.12) !important;
}
.el-message-box__title {
  font-size: 18px !important;
  font-weight: 800 !important;
  color: #2F3542 !important;
}
.el-message-box__header {
  padding-bottom: 12px !important;
}
.el-message-box__content {
  font-size: 15px !important;
  color: #57606F !important;
  font-weight: 500 !important;
  padding: 12px 0 !important;
}
.el-message-box__btns {
  padding-top: 12px !important;
}
.el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #4FACFE, #00F2FE) !important;
  border: none !important;
  border-radius: 12px !important;
  font-weight: 800 !important;
  padding: 0 24px !important;
  height: 38px !important;
}
.el-message-box__btns .el-button--primary:hover {
  box-shadow: 0 4px 12px rgba(79, 172, 254, 0.35) !important;
}
.el-message-box__btns .el-button:not(.el-button--primary) {
  border-radius: 12px !important;
  font-weight: 700 !important;
  border: 2px solid #FFE0E6 !important;
  height: 38px !important;
  padding: 0 20px !important;
}
.el-message-box__status.el-icon {
  color: #FC6076 !important;
}
.el-overlay.is-message-box {
  background-color: rgba(47, 53, 66, 0.3) !important;
}

/* ===== 全局多巴胺风格：ElDialog ===== */
.el-dialog {
  border-radius: 20px !important;
}
.el-dialog__header {
  border-bottom: 2px solid #FFF0F3;
}
.el-dialog__title {
  font-weight: 800 !important;
  color: #2F3542 !important;
  font-size: 18px !important;
}

/* ===== 全局多巴胺风格：ElMessage 提示 ===== */
.el-message {
  border-radius: 14px !important;
  border: 2px solid #FFE0E6 !important;
  box-shadow: 0 8px 24px rgba(252, 96, 118, 0.1) !important;
  font-weight: 700 !important;
}
.el-message--success {
  border-color: #D4EDDA !important;
}
.el-message--warning {
  border-color: #FFF3CD !important;
}
.el-message--error {
  border-color: #F8D7DA !important;
}
</style>
