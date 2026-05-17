<template>
  <div>
    <h2>内容发布</h2>
    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>待发布内容</span>
        <el-button style="float: right; padding: 3px 0;" type="text" @click="loadContents">刷新</el-button>
      </div>
      <el-table :data="pendingPublishContents" border>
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
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="showPublishDialog(scope.row)">
              发布
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="pendingPublishContents.length === 0" description="暂无待发布内容"></el-empty>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>已发布内容</span>
      </div>
      <el-table :data="publishedContents" border>
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.type === 'ARTICLE'">文章</el-tag>
            <el-tag v-else-if="scope.row.type === 'COMMENT'" type="success">评论</el-tag>
            <el-tag v-else-if="scope.row.type === 'VIDEO'" type="warning">视频</el-tag>
            <el-tag v-else type="info">图片</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120"></el-table-column>
        <el-table-column prop="publishChannel" label="发布渠道" width="120"></el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180"></el-table-column>
      </el-table>
      <el-empty v-if="publishedContents.length === 0" description="暂无已发布内容"></el-empty>
    </el-card>

    <el-dialog title="发布内容" :visible.sync="publishDialogVisible" width="550px">
      <el-form :model="publishForm" label-width="100px">
        <el-form-item label="内容标题">
          <el-input :value="publishForm.title" disabled></el-input>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-tag :type="getRiskTagType(publishForm.riskLevel)">{{ getRiskLevelText(publishForm.riskLevel) }}</el-tag>
        </el-form-item>
        <el-form-item label="发布渠道">
          <el-select 
            v-model="publishForm.channel" 
            placeholder="请选择或输入发布渠道"
            filterable
            allow-create
            style="width: 100%">
            <el-option label="官网" value="官网"></el-option>
            <el-option label="移动APP" value="移动APP"></el-option>
            <el-option label="微信小程序" value="微信小程序"></el-option>
            <el-option label="第三方平台" value="第三方平台"></el-option>
            <el-option label="自媒体账号" value="自媒体账号"></el-option>
            <el-option label="官方公众号" value="官方公众号"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="publishDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="publishContent" :loading="submitting">确认发布</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'PublishContent',
  data() {
    return {
      pendingPublishContents: [],
      publishedContents: [],
      publishDialogVisible: false,
      publishForm: {
        id: '',
        title: '',
        riskLevel: '',
        channel: ''
      },
      submitting: false
    }
  },
  mounted() {
    this.loadContents()
  },
  methods: {
    async loadContents() {
      try {
        const res = await this.$http.get('/api/content/list')
        if (res.data.code === 200) {
          const allContents = res.data.data
          this.pendingPublishContents = allContents.filter(c => c.status === 'PENDING_PUBLISH')
          this.publishedContents = allContents.filter(c => c.status === 'PUBLISHED')
        }
      } catch (e) {
        console.error(e)
      }
    },
    showPublishDialog(row) {
      this.publishForm.id = row.id
      this.publishForm.title = row.title
      this.publishForm.riskLevel = row.riskLevel
      this.publishForm.channel = ''
      this.publishDialogVisible = true
    },
    getRiskTagType(level) {
      if (level === 'LOW') return 'success'
      if (level === 'MEDIUM') return 'warning'
      if (level === 'HIGH') return 'danger'
      return 'info'
    },
    getRiskLevelText(level) {
      if (level === 'LOW') return '低风险'
      if (level === 'MEDIUM') return '中风险'
      if (level === 'HIGH') return '高风险'
      return level
    },
    async publishContent() {
      if (!this.publishForm.channel) {
        this.$message.warning('请选择发布渠道')
        return
      }
      this.submitting = true
      try {
        const res = await this.$http.post(`/api/content/publish/${this.publishForm.id}`, {
          channel: this.publishForm.channel
        })
        if (res.data.code === 200) {
          this.$message.success('发布成功！')
          this.publishDialogVisible = false
          this.loadContents()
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
