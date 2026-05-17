<template>
  <div class="home">
    <h2>欢迎使用内容审核发布系统</h2>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>内容总量</span>
          </div>
          <div class="card-content">{{ statistics.totalSubmitted || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>待审核</span>
          </div>
          <div class="card-content" style="color: #E6A23C;">{{ statistics.pendingAuditCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>已通过</span>
          </div>
          <div class="card-content" style="color: #67C23A;">{{ statistics.totalApproved || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>审核通过率</span>
          </div>
          <div class="card-content" style="color: #409EFF;">{{ statistics.approvalRate || 0 }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>系统功能说明</span>
      </div>
      <ul>
        <li>用户提交内容后，系统根据类型进入不同审核队列</li>
        <li>系统根据敏感词命中情况自动计算审核风险等级</li>
        <li>低风险内容可以自动通过并进入待发布状态</li>
        <li>高风险内容必须进入人工审核并锁定发布入口</li>
        <li>审核驳回后，用户可以修改内容后重新提交审核</li>
        <li>内容发布成功后，系统记录发布时间和发布渠道</li>
        <li>内容被举报后，系统自动下架并生成复审任务</li>
        <li>复审通过后，系统恢复内容展示并记录处理结论</li>
        <li>定时任务扫描长时间未审核内容并提醒审核人员</li>
        <li>系统统计审核通过率、驳回原因和举报处理时长</li>
      </ul>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Home',
  data() {
    return {
      statistics: {}
    }
  },
  mounted() {
    this.loadStatistics()
  },
  methods: {
    async loadStatistics() {
      try {
        const res = await this.$http.get('/api/content/statistics')
        if (res.data.code === 200) {
          this.statistics = res.data.data
        }
      } catch (e) {
        console.error(e)
      }
    }
  }
}
</script>

<style scoped>
.home h2 {
  margin-bottom: 20px;
}

.card-header {
  font-weight: bold;
}

.card-content {
  font-size: 32px;
  text-align: center;
  padding: 20px 0;
}

ul {
  line-height: 2;
  padding-left: 20px;
}
</style>
