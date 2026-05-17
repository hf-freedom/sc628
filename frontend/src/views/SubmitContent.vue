<template>
  <div>
    <h2>提交内容</h2>
    <el-card style="margin-top: 20px;">
      <el-form :model="contentForm" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="contentForm.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="contentForm.author" placeholder="请输入作者"></el-input>
        </el-form-item>
        <el-form-item label="内容类型">
          <el-select v-model="contentForm.type" placeholder="请选择内容类型">
            <el-option label="文章" value="ARTICLE"></el-option>
            <el-option label="评论" value="COMMENT"></el-option>
            <el-option label="视频" value="VIDEO"></el-option>
            <el-option label="图片" value="IMAGE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            type="textarea"
            :rows="10"
            v-model="contentForm.content"
            placeholder="请输入内容（包含暴力、色情、赌博等敏感词将触发风险检测）">
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitContent" :loading="submitting">提交审核</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>我的内容</span>
        <el-button style="float: right; padding: 3px 0;" type="text" @click="loadContents">刷新</el-button>
      </div>
      <el-table :data="contents" border>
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
        <el-table-column prop="status" label="状态" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 'PENDING_REVIEW'" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 'PENDING_PUBLISH'" type="info">待发布</el-tag>
            <el-tag v-else-if="scope.row.status === 'PUBLISHED'" type="success">已发布</el-tag>
            <el-tag v-else-if="scope.row.status === 'REJECTED'" type="danger">已驳回</el-tag>
            <el-tag v-else-if="scope.row.status === 'TAKEN_DOWN'" type="danger">已下架</el-tag>
            <el-tag v-else>{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hitSensitiveWords" label="命中敏感词">
          <template slot-scope="scope">
            <el-tag v-for="word in scope.row.hitSensitiveWords" :key="word" size="mini" type="danger" style="margin-right: 5px;">
              {{ word }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button v-if="scope.row.status === 'REJECTED'" size="mini" type="primary" @click="showResubmitDialog(scope.row)">重新提交</el-button>
            <el-button v-if="scope.row.status === 'PUBLISHED'" size="mini" type="warning" @click="showReportDialog(scope.row)">举报</el-button>
            <el-tooltip v-else-if="scope.row.status !== 'REJECTED'" content="仅已发布内容可举报" placement="top">
              <el-button size="mini" type="warning" disabled>举报</el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="重新提交内容" :visible.sync="resubmitDialogVisible" width="600px">
      <el-form :model="resubmitForm" label-width="100px">
        <el-form-item label="驳回原因">
          <el-input :value="resubmitForm.rejectReason" disabled></el-input>
        </el-form-item>
        <el-form-item label="修改内容">
          <el-input
            type="textarea"
            :rows="8"
            v-model="resubmitForm.content"
            placeholder="请修改后重新提交">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="resubmitDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="resubmitContent" :loading="submitting">提交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="举报内容" :visible.sync="reportDialogVisible" width="500px">
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="举报原因">
          <el-input type="textarea" v-model="reportForm.reason" placeholder="请输入举报原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="reportDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReport" :loading="submitting">提交举报</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'SubmitContent',
  data() {
    return {
      contentForm: {
        title: '',
        author: '',
        type: '',
        content: ''
      },
      submitting: false,
      contents: [],
      resubmitDialogVisible: false,
      resubmitForm: {
        id: '',
        content: '',
        rejectReason: ''
      },
      reportDialogVisible: false,
      reportForm: {
        contentId: '',
        reason: ''
      }
    }
  },
  mounted() {
    this.loadContents()
  },
  methods: {
    async submitContent() {
      if (!this.contentForm.title || !this.contentForm.type || !this.contentForm.content) {
        this.$message.warning('请填写完整信息')
        return
      }
      this.submitting = true
      try {
        const res = await this.$http.post('/api/content/submit', this.contentForm)
        if (res.data.code === 200) {
          this.$message.success('提交成功！')
          this.contentForm = { title: '', author: '', type: '', content: '' }
          this.loadContents()
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('提交失败')
      } finally {
        this.submitting = false
      }
    },
    async loadContents() {
      try {
        const res = await this.$http.get('/api/content/list')
        if (res.data.code === 200) {
          this.contents = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    },
    showResubmitDialog(row) {
      this.resubmitForm = {
        id: row.id,
        content: row.content,
        rejectReason: row.rejectReason
      }
      this.resubmitDialogVisible = true
    },
    async resubmitContent() {
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/resubmit/${this.resubmitForm.id}`, {
          content: this.resubmitForm.content
        })
        if (res.data.code === 200) {
          this.$message.success('重新提交成功！')
          this.resubmitDialogVisible = false
          this.loadContents()
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('提交失败')
      } finally {
        this.submitting = false
      }
    },
    showReportDialog(row) {
      this.reportForm.contentId = row.id
      this.reportForm.reason = ''
      this.reportDialogVisible = true
    },
    async submitReport() {
      if (!this.reportForm.reason) {
        this.$message.warning('请填写举报原因')
        return
      }
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/report/${this.reportForm.contentId}`, {
          reason: this.reportForm.reason
        })
        if (res.data.code === 200) {
          this.$message.success('举报成功，内容已自动下架！')
          this.reportDialogVisible = false
          this.loadContents()
        } else {
          this.$message.error(res.data.message)
        }
      } catch (e) {
        this.$message.error('举报失败')
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>
