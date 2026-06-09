<template>
  <div class="app-footer">
    <div class="footer-content">
      <span>DrawioX ©{{ currentYear }} Created by <a href="https://www.changhui.org.cn/" target="_blank" rel="noopener noreferrer">SIA</a></span>
      <span class="separator">|</span>
      <span>基于 Vue3 + Element Plus 构建</span>
    </div>
  </div>
</template>

<script setup lang="ts">
const currentYear = new Date().getFullYear()
</script>

<style scoped lang="scss">
.app-footer {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.footer-content {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #ccc;

  a {
    color: #ccc;
    text-decoration: none;

    &:hover {
      color: #fff;
    }
  }

  .separator {
    color: #666;
  }
}
</style>