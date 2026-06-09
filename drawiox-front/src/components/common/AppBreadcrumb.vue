<template>
  <el-breadcrumb class="app-breadcrumb" separator="/">
    <el-breadcrumb-item
      v-for="(item, index) in breadcrumbs"
      :key="index"
      :to="item.path"
    >
      {{ item.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

interface BreadcrumbItem {
  title: string
  path?: string
}

const breadcrumbs = computed<BreadcrumbItem[]>(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  const items: BreadcrumbItem[] = []

  matched.forEach((item, index) => {
    if (item.meta?.title) {
      items.push({
        title: item.meta.title as string,
        path: index === matched.length - 1 ? undefined : item.path
      })
    }
  })

  // 如果没有面包屑，显示首页
  if (items.length === 0) {
    items.push({
      title: '首页',
      path: '/dashboard'
    })
  }

  return items
})
</script>

<style scoped lang="scss">
.app-breadcrumb {
  margin-bottom: 20px;
  font-size: 14px;

  :deep(.el-breadcrumb__item) {
    .el-breadcrumb__inner {
      color: #666;
      font-weight: normal;

      &:hover {
        color: #409eff;
      }

      &.is-link {
        color: #666;

        &:hover {
          color: #409eff;
        }
      }
    }

    &:last-child {
      .el-breadcrumb__inner {
        color: #333;
        font-weight: bold;
      }
    }
  }
}
</style>