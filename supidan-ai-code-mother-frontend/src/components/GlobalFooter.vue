<template>
  <a-layout-footer class="footer">
    <span class="footer-text">AI 应用生成平台</span>
  </a-layout-footer>
</template>

<style scoped>
.footer {
  background: transparent;
  text-align: center;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 10;
  padding-bottom: 12px;
  pointer-events: none;
}

.footer-text {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.2);
  letter-spacing: 0.05em;
}
</style>
