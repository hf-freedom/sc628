<template>
  <div>
    <h2>统计分析</h2>
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>内容总量</span>
          </div>
          <div class="card-content">{{ statistics.totalSubmitted || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>审核通过率</span>
          </div>
          <div class="card-content" style="color: #67C23A;">{{ statistics.approvalRate || 0 }}%</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>待审核数量</span>
          </div>
          <div class="card-content" style="color: #E6A23C;">{{ statistics.pendingAuditCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>举报总量</span>
          </div>
          <div class="card-content" style="color: #909399;">{{ statistics.totalReports || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>待处理举报</span>
          </div>
          <div class="card-content" style="color: #F56C6C;">{{ statistics.pendingReports || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>已处理举报</span>
          </div>
          <div class="card-content" style="color: #67C23A;">{{ statistics.reviewedReports || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>驳回原因统计</span>
        <el-button style="float: right; padding: 3px 0;" type="text" @click="loadStatistics">刷新</el-button>
      </div>
      <el-table :data="rejectReasonList" border>
        <el-table-column prop="reason" label="驳回原因"></el-table-column>
        <el-table-column prop="count" label="次数" width="120"></el-table-column>
      </el-table>
      <el-empty v-if="rejectReasonList.length === 0" description="暂无驳回记录"></el-empty>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>举报处理时长统计</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="8">
          <div style="padding: 20px; text-align: center;">
            <div style="font-size: 14px; color: #909399; margin-bottom: 10px;">平均处理时长</div>
            <div style="font-size: 32px; color: #409EFF; font-weight: bold;">
              {{ statistics.avgReportHandleTimeHours || 0 }}h
            </div>
            <div style="font-size: 12px; color: #C0C4CC; margin-top: 5px;">
              {{ formatHours(statistics.avgReportHandleTimeHours) }}
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div style="padding: 20px; text-align: center;">
            <div style="font-size: 14px; color: #909399; margin-bottom: 10px;">最快处理时长</div>
            <div style="font-size: 32px; color: #67C23A; font-weight: bold;">
              {{ statistics.minReportHandleTimeHours || 0 }}h
            </div>
            <div style="font-size: 12px; color: #C0C4CC; margin-top: 5px;">
              {{ formatHours(statistics.minReportHandleTimeHours) }}
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div style="padding: 20px; text-align: center;">
            <div style="font-size: 14px; color: #909399; margin-bottom: 10px;">最慢处理时长</div>
            <div style="font-size: 32px; color: #F56C6C; font-weight: bold;">
              {{ statistics.maxReportHandleTimeHours || 0 }}h
            </div>
            <div style="font-size: 12px; color: #C0C4CC; margin-top: 5px;">
              {{ formatHours(statistics.maxReportHandleTimeHours) }}
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>内容分类统计</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="12">
          <div style="padding: 20px;">
            <h4>按类型统计</h4>
            <el-descriptions border>
              <el-descriptions-item label="文章">{{ typeCounts.ARTICLE || 0 }}</el-descriptions-item>
              <el-descriptions-item label="评论">{{ typeCounts.COMMENT || 0 }}</el-descriptions-item>
              <el-descriptions-item label="视频">{{ typeCounts.VIDEO || 0 }}</el-descriptions-item>
              <el-descriptions-item label="图片">{{ typeCounts.IMAGE || 0 }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
        <el-col :span="12">
          <div style="padding: 20px;">
            <h4>按风险等级统计</h4>
            <el-descriptions border>
              <el-descriptions-item label="低风险" contentStyle="{color: '#67C23A'}">{{ riskCounts.LOW || 0 }}</el-descriptions-item>
              <el-descriptions-item label="中风险" contentStyle="{color: '#E6A23C'}">{{ riskCounts.MEDIUM || 0 }}</el-descriptions-item>
              <el-descriptions-item label="高风险" contentStyle="{color: '#F56C6C'}">{{ riskCounts.HIGH || 0 }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Statistics',
  data() {
    return {
      statistics: {},
      rejectReasonList: [],
      typeCounts: {},
      riskCounts: {}
    }
  },
  mounted() {
    this.loadStatistics()
  },
  methods: {
    formatHours(hours) {
      if (!hours) return '0分钟'
      const h = Math.floor(hours)
      const m = Math.round((hours - h) * 60)
      if (h > 0 && m > 0) return `${h}小时${m}分钟`
      if (h > 0) return `${h}小时`
      return `${m}分钟`
    },
    async loadStatistics() {
      try {
        const res = await this.$http.get('/api/content/statistics')
        if (res.data.code === 200) {
          this.statistics = res.data.data
          if (this.statistics.rejectReasons) {
            this.rejectReasonList = Object.keys(this.statistics.rejectReasons).map(key => ({
              reason: key,
              count: this.statistics.rejectReasons[key]
            }))
          }
        }
        const contentRes = await this.$http.get('/api/content/list')
        if (contentRes.data.code === 200) {
          const contents = contentRes.data.data
          this.typeCounts = contents.reduce((acc, c) => {
            acc[c.type] = (acc[c.type] || 0) + 1
            return acc
          }, {})
          this.riskCounts = contents.reduce((acc, c) => {
            acc[c.riskLevel] = (acc[c.riskLevel] || 0) + 1
            return acc
          }, {})
        }
      } catch (e) {
        console.error(e)
      }
    }
  }
}
</script>

<style scoped>
.card-header {
  font-weight: bold;
}

.card-content {
  font-size: 32px;
  text-align: center;
  padding: 20px 0;
}
</style>
