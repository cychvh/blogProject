<template>
  <div class="statistics">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div slot="header">博客总数</div>
          <div class="data-box">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div slot="header">本月发布</div>
          <div class="data-box">{{ stats.monthly || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div slot="header">今日发布</div>
          <div class="data-box">{{ stats.today || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="chart-card">
      <div slot="header">博客发布趋势</div>
      <div ref="trendChart" style="height: 400px"></div>
    </el-card>
  </div>
</template>

<script>
import echarts from 'echarts'  // 直接导入echarts

export default {
  name: 'Statistics',
  data() {
    return {
      stats: {
        total: 0,
        monthly: 0,
        today: 0
      },
      chart: null,
      chartData: []
    }
  },
  async mounted() {
    await this.fetchStatistics()
    await this.fetchTrend()
    this.$nextTick(() => {
      this.initChart()
    })
    window.addEventListener('resize', this.resizeChart)
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose()
    }
    window.removeEventListener('resize', this.resizeChart)
  },
  methods: {
    async fetchStatistics() {
      try {
        const { data } = await this.$http.get('/api/statistics/blog')
        this.stats = data
      } catch (error) {
        console.error('获取统计数据失败:', error)
        this.$message.error('获取统计数据失败')
      }
    },
    async fetchTrend() {
      try {
        const { data } = await this.$http.get('/api/statistics/trend')
        this.chartData = data
        if (this.chart) {
          this.setChartOption()
        }
      } catch (error) {
        console.error('获取趋势数据失败:', error)
        this.$message.error('获取趋势数据失败')
      }
    },
    initChart() {
      if (!this.chart && this.$refs.trendChart) {
        this.chart = echarts.init(this.$refs.trendChart)
        this.setChartOption()
      }
    },
    setChartOption() {
      if (!this.chart || !this.chartData.length) return
      
      const option = {
        title: {
          text: '近30天博客发布趋势'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: this.chartData.map(item => item.date),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          minInterval: 1
        },
        series: [{
          name: '发布数量',
          data: this.chartData.map(item => item.count),
          type: 'line',
          smooth: true,
          areaStyle: {
            opacity: 0.3
          },
          itemStyle: {
            color: '#409EFF'
          }
        }]
      }
      this.chart.setOption(option)
    },
    resizeChart() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  }
}
</script>

<style scoped>
.statistics {
  padding: 20px;
}
.data-box {
  font-size: 24px;
  font-weight: bold;
  text-align: center;
  color: #409EFF;
  padding: 20px 0;
}
.chart-card {
  margin-top: 20px;
}
.el-card {
  margin-bottom: 20px;
}
</style>
