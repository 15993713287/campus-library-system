<template>
  <el-card shadow="never">
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="姓名 / 借书证号 / 院系" clearable style="width: 240px"
                @keyup.enter="handleSearch" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
        <el-option label="正常" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <div class="toolbar">
      <span class="tip">共 {{ total }} 位读者</span>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增读者</el-button>
    </div>

    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="readerNo" label="借书证号" width="130" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" align="center" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="department" label="院系/班级" min-width="150" />
      <el-table-column prop="maxBorrow" label="可借上限" width="90" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination background layout="total, prev, pager, next, sizes" :total="total"
                     v-model:current-page="query.pageNo" v-model:page-size="query.pageSize"
                     :page-sizes="[5, 10, 20, 50]" @current-change="loadList" @size-change="handleSearch" />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑读者' : '新增读者'" width="520px" @closed="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="借书证号" prop="readerNo">
          <el-input v-model="form.readerNo" placeholder="如 2023010101" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="11 位手机号" />
        </el-form-item>
        <el-form-item label="院系/班级">
          <el-input v-model="form.department" placeholder="如 软件工程2301" />
        </el-form-item>
        <el-form-item label="可借上限" prop="maxBorrow">
          <el-input-number v-model="form.maxBorrow" :min="1" :max="20" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { addReader, deleteReader, getReaderPage, updateReader } from '../api'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({ pageNo: 1, pageSize: 10, keyword: '', status: null })
const dialogVisible = ref(false)
const formRef = ref()

const form = reactive({
  id: null, readerNo: '', name: '', gender: '男', phone: '',
  department: '', maxBorrow: 5, status: 1
})

const rules = {
  readerNo: [
    { required: true, message: '请输入借书证号', trigger: 'blur' },
    { pattern: /^[0-9A-Za-z]{4,20}$/, message: '4~20 位数字或字母', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
  maxBorrow: [{ required: true, message: '请输入可借上限', trigger: 'blur' }]
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await getReaderPage({
      pageNo: query.pageNo,
      pageSize: query.pageSize,
      keyword: query.keyword,
      status: query.status
    })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNo = 1
  loadList()
}

const handleReset = () => {
  query.keyword = ''
  query.status = null
  query.pageNo = 1
  loadList()
}

const openDialog = (row) => {
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(form, {
    id: null, readerNo: '', name: '', gender: '男', phone: '',
    department: '', maxBorrow: 5, status: 1
  })
  formRef.value && formRef.value.clearValidate()
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) {
        await updateReader(form)
        ElMessage.success('修改成功')
      } else {
        await addReader(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadList()
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `确定删除读者「${row.name}」吗？已有借阅记录的读者不能删除，只能改为停用。`,
    '删除确认',
    { type: 'warning' }
  )
  await deleteReader(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.tip {
  color: #909399;
  font-size: 13px;
}
</style>
