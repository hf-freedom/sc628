<template>
  <div>
    <h2>举报管理</h2>
    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>待复审举报</span>
        <el-button style="float: right; padding: 3px 0;" type="text" @click="loadReports">刷新</el-button>
      </div>
      <el-table :data="pendingReports" border>
        <el-table-column prop="contentId" label="内容ID" width="200"></el-table-column>
        <el-table-column prop="reason" label="举报原因" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reporter" label="举报人" width="120"></el-table-column>
        <el-table-column prop="reportTime" label="举报时间" width="180"></el-table-column>
        <el-table-column label="操作" width="300">
          <template slot-scope="scope">
            <el-button size="mini" type="success" @click="showReviewDialog(scope.row, true)">复审通过</el-button>
            <el-button size="mini" type="danger" @click="showReviewDialog(scope.row, false)">复审驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingReports.length === 0" description="暂无待复审举报"></el-empty>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>已处理举报</span>
      </div>
      <el-table :data="reviewedReports" border>
        <el-table-column prop="contentId" label="内容ID" width="200"></el-table-column>
        <el-table-column prop="reason" label="举报原因" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewResult" label="处理结果" width="200"></el-table-column>
        <el-table-column prop="reportTime" label="举报时间" width="180"></el-table-column>
        <el-table-column prop="reviewTime" label="处理时间" width="180"></el-table-column>
      </el-table>
      <el-empty v-if="reviewedReports.length === 0" description="暂无已处理举报"></el-empty>
    </el-card>

    <el-dialog title="处理举报" :visible.sync="reviewDialogVisible" width="500px">
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-input type="textarea" v-model="reviewForm.result" placeholder="请输入处理结果说明"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="reviewDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submitting">确认处理</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ReportManage',
  data() {
    return {
      pendingReports: [],
      reviewedReports: [],
      reviewDialogVisible: false,
      reviewForm: {
        reportId: '',
        approved: false,
        result: ''
      },
      submitting: false
    }
  },
  mounted() {
    this.loadReports()
  },
  methods: {
    async loadReports() {
      try {
        const res = await this.$http.get('/api/content/reports')
        if (res.data.code === 200) {
          const allReports = res.data.data
          this.pendingReports = allReports.filter(r => !r.reviewed)
          this.reviewedReports = allReports.filter(r => r.reviewed)
        }
      } catch (e) {
        console.error(e)
      }
    },
    showReviewDialog(row, approved) {
      this.reviewForm.reportId = row.id
      this.reviewForm.approved = approved
      this.reviewForm.result = approved ? '内容恢复展示' : '内容维持下架状态'
      this.reviewDialogVisible = true
    },
    async submitReview() {
      if (!this.reviewForm.result) {
        this.$message.warning('请填写处理结果')
        return
      }
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/review-report/${this.reviewForm.reportId}`, {
          approved: this.reviewForm.approved,
          result: this.reviewForm.result
        })
        if (res.data.code === 200) {
          this.$message.success('处理成功！')
          this.reviewDialogVisible = false
          this.loadReports()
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
