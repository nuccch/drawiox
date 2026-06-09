<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <AppHeader />
    </el-header>
    <el-container class="layout-main">
      <el-aside class="layout-aside" width="200px">
        <AppSidebar />
      </el-aside>
      <el-main class="layout-content">
        <AppBreadcrumb />
        <div class="page-content">
          <router-view />
        </div>
      </el-main>
    </el-container>
    <el-footer class="layout-footer">
      <AppFooter />
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import AppHeader from '@/components/common/AppHeader.vue'
import AppSidebar from '@/components/common/AppSidebar.vue'
import AppBreadcrumb from '@/components/common/AppBreadcrumb.vue'
import AppFooter from '@/components/common/AppFooter.vue'
</script>

<style scoped lang="scss">
.layout-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-header {
  background: linear-gradient(to bottom, #e6e9ed, #f0f2f5);
  border-bottom: 1px solid #e7e0e0;
  padding: 0;
  height: 64px;
  line-height: 64px;
}

.layout-main {
  flex: 1;
  overflow: hidden;
}

.layout-aside {
  background-color: #ffffff;
  border-right: 1px solid #e7e0e0;
  overflow-y: auto;
}

.layout-content {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.page-content {
  min-height: calc(100vh - 200px);
}

.layout-footer {
  background: #404040;
  color: #fff;
  text-align: center;
  height: 40px;
  line-height: 40px;
  font-size: 14px;
}
</style>