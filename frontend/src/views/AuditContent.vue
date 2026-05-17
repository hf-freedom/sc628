<template>
  <div>
    <h2>内容审核</h2>
    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>待审核内容</span>
        <el-button style="float: right; padding: 3px 0;" type="text" @click="loadPendingContents">刷新</el-button>
      </div>
      <el-table :data="pendingContents" border>
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.type === 'ARTICLE'">文章</el-tag>
            <el-tag v-else-if="scope.row.type === 'COMMENT'" type="success">评论</el-tag>
            <el-tag v-else-if="scope.row.type === 'VIDEO'" type="warning">视频</el-tag>
            <el-tag v-else type="info">图片</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.riskLevel === 'LOW'" type="success">低风险</el-tag>
            <el-tag v-else-if="scope.row.riskLevel === 'MEDIUM'" type="warning">中风险</el-tag>
            <el-tag v-else type="danger">高风险</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120"></el-table-column>
        <el-table-column prop="content" label="内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="hitSensitiveWords" label="命中敏感词" width="200">
          <template slot-scope="scope">
            <el-tag v-for="word in scope.row.hitSensitiveWords" :key="word" size="mini" type="danger" style="margin-right: 5px;">
              {{ word }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template slot-scope="scope">
            <el-button size="mini" type="success" @click="approveContent(scope.row)">通过</el-button>
            <el-button size="mini" type="danger" @click="showRejectDialog(scope.row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingContents.length === 0" description="暂无待审核内容"></el-empty>
    </el-card>

    <el-dialog title="驳回内容" :visible.sync="rejectDialogVisible" width="500px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="驳回原因">
          <el-input type="textarea" v-model="rejectForm.reason" placeholder="请输入驳回原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="rejectContent" :loading="submitting">确认驳回</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'AuditContent',
  data() {
    return {
      pendingContents: [],
      rejectDialogVisible: false,
      rejectForm: {
        id: '',
        reason: ''
      },
      submitting: false
    }
  },
  mounted() {
    this.loadPendingContents()
  },
  methods: {
    async loadPendingContents() {
      try {
        const res = await this.$http.get('/api/content/pending')
        if (res.data.code === 200) {
          this.pendingContents = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    },
    async approveContent(row) {
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/approve/${row.id}`, {})
        if (res.data.code === 200) {
          this.$message.success('审核通过成功！')
          this.loadPendingContents()
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.submitting = false
      }
    },
    showRejectDialog(row) {
      this.rejectForm.id = row.id
      this.rejectForm.reason = ''
      this.rejectDialogVisible = true
    },
    async rejectContent() {
      if (!this.rejectForm.reason) {
        this.$message.warning('请填写驳回原因')
        return
      }
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/reject/${this.rejectForm.id}`, {
          reason: this.rejectForm.reason
        })
        if (res.data.code === 200) {
          this.$message.success('驳回成功！')
          this.rejectDialogVisible = false
          this.loadPendingContents()
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>
