<template>
  <div class="user-management">
    <div class="toolbar">
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        新建用户
      </el-button>
      <el-button @click="loadUsers">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户"
        style="width: 200px; margin-left: auto"
        clearable
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 用户列表 -->
    <el-table
      :data="userList"
      v-loading="loading"
      style="margin-top: 20px"
    >
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userName" label="用户名" width="120" />
      <el-table-column prop="nickName" label="昵称" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="roles" label="角色" width="120">
        <template #default="{ row }">
          <el-tag
            v-for="role in row.roles"
            :key="role"
            :type="role === 'admin' ? 'danger' : 'primary'"
            size="small"
            style="margin-right: 5px"
          >
            {{ role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            text
            @click="showEditDialog(row)"
          >
            编辑
          </el-button>
          <el-button
            type="primary"
            text
            @click="showRoleDialog(row)"
          >
            角色
          </el-button>
          <el-button
            type="danger"
            text
            @click="deleteUser(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; justify-content: flex-end"
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />

    <!-- 新建/编辑用户对话框 -->
    <el-dialog
      v-model="userDialogVisible"
      :title="isEditMode ? '编辑用户' : '新建用户'"
      width="500px"
    >
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.userName" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="userForm.nickName" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item v-if="!isEditMode" label="密码">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveUser">确定</el-button>
      </template>
    </el-dialog>

    <!-- 角色管理对话框 -->
    <el-dialog
      v-model="roleDialogVisible"
      title="角色管理"
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ currentUser?.nickName || currentUser?.userName }}</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="roleForm.roles">
            <el-checkbox label="admin">管理员</el-checkbox>
            <el-checkbox label="user">普通用户</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Refresh,
  Search
} from '@element-plus/icons-vue'

// 状态
const loading = ref(false)
const searchKeyword = ref('')
const userList = ref<any[]>([])

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const userDialogVisible = ref(false)
const roleDialogVisible = ref(false)
const isEditMode = ref(false)
const currentUser = ref<any>(null)

// 表单
const userForm = reactive({
  id: 0,
  userName: '',
  nickName: '',
  email: '',
  password: ''
})

const roleForm = reactive({
  roles: [] as string[]
})

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    // 这里将调用实际的API
    // const response = await userApi.getUsers({
    //   page: pagination.page,
    //   pageSize: pagination.pageSize,
    //   keyword: searchKeyword.value
    // })

    // 模拟数据
    userList.value = [
      {
        id: 1,
        userName: 'admin',
        nickName: '管理员',
        email: 'admin@example.com',
        roles: ['admin'],
        createTime: '2025-01-01 10:00'
      },
      {
        id: 2,
        userName: 'user1',
        nickName: '用户1',
        email: 'user1@example.com',
        roles: ['user'],
        createTime: '2025-01-02 14:30'
      }
    ]
    pagination.total = 2
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}



// 搜索用户
const handleSearch = () => {
  pagination.page = 1
  loadUsers()
}

// 显示新建用户对话框
const showCreateDialog = () => {
  isEditMode.value = false
  Object.assign(userForm, {
    id: 0,
    userName: '',
    nickName: '',
    email: '',
    password: ''
  })
  userDialogVisible.value = true
}

// 显示编辑用户对话框
const showEditDialog = (user: any) => {
  isEditMode.value = true
  Object.assign(userForm, {
    id: user.id,
    userName: user.userName,
    nickName: user.nickName,
    email: user.email,
    password: ''
  })
  userDialogVisible.value = true
}

// 保存用户
const handleSaveUser = async () => {
  try {
    // 这里将调用实际的API
    // if (isEditMode.value) {
    //   await userApi.updateUser(userForm)
    // } else {
    //   await userApi.createUser(userForm)
    // }

    ElMessage.success(isEditMode.value ? '更新成功' : '创建成功')
    userDialogVisible.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 显示角色管理对话框
const showRoleDialog = (user: any) => {
  currentUser.value = user
  roleForm.roles = [...user.roles]
  roleDialogVisible.value = true
}

// 保存角色
const handleSaveRoles = async () => {
  try {
    // 这里将调用实际的API
    // await userApi.updateRoles({
    //   id: currentUser.value.id,
    //   roles: roleForm.roles
    // })

    ElMessage.success('角色更新成功')
    roleDialogVisible.value = false
    loadUsers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除用户
const deleteUser = async (user: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户"${user.nickName || user.userName}"吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 这里将调用实际的API
    // await userApi.deleteUser(user.id)

    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 分页变更
const handlePageChange = (page: number) => {
  pagination.page = page
  loadUsers()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  loadUsers()
}

// 初始化
onMounted(() => {
  loadUsers()
})
</script>

<style scoped lang="scss">
.user-management {
  .toolbar {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 20px;
  }
}
</style>