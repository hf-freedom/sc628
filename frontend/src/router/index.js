import Vue from 'vue'
import VueRouter from 'vue-router'
import Home from '../views/Home.vue'
import SubmitContent from '../views/SubmitContent.vue'
import AuditContent from '../views/AuditContent.vue'
import PublishContent from '../views/PublishContent.vue'
import ReportManage from '../views/ReportManage.vue'
import Statistics from '../views/Statistics.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/submit',
    name: 'SubmitContent',
    component: SubmitContent
  },
  {
    path: '/audit',
    name: 'AuditContent',
    component: AuditContent
  },
  {
    path: '/publish',
    name: 'PublishContent',
    component: PublishContent
  },
  {
    path: '/report',
    name: 'ReportManage',
    component: ReportManage
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: Statistics
  }
]

const router = new VueRouter({
  mode: 'history',
  routes
})

export default router
