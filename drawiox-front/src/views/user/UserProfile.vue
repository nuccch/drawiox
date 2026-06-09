<template>
  <div class="user-profile">
    <el-card>
      <template #header>
        <span>个人资料</span>
      </template>
      <el-form :model="userForm" label-width="100px" style="max-width: 600px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.userName" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="userForm.nickName" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/modules/auth'
import { userApi } from '@/api/modules/user'

const authStore = useAuthStore()

const userForm = reactive({
  userName: authStore.user?.userName || '',
  nickName: authStore.user?.nickName || '',
  email: authStore.user?.email || ''
})

const handleSave = async () => {
  try {
    await userApi.updateProfile({ nickName: userForm.nickName, email: userForm.email })
    authStore.user!.nickName = userForm.nickName
    authStore.user!.email = userForm.email
    localStorage.setItem('user', JSON.stringify(authStore.user))
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}
</script>

<style scoped lang="scss">
.user-profile {
  padding: 20px;
}
</style>