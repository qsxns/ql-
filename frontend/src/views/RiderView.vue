<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>
            <el-row justify="space-between" align="middle">
              <span>可接订单（待配送）</span>
              <el-select v-model="riderId" style="width:140px">
                <el-option v-for="r in riders" :key="r.id" :label="r.realName" :value="r.id" />
              </el-select>
            </el-row>
          </template>
          <div v-if="!available.length" class="empty">暂无待配送订单</div>
          <el-table :data="available" stripe>
            <el-table-column label="订单号" width="110">
              <template #default="{row}">#{{ row.orderNo?.slice(-8) }}</template>
            </el-table-column>
            <el-table-column prop="addressDetail" label="地址" />
            <el-table-column label="金额" width="80">
              <template #default="{row}">&yen;{{ row.totalAmount }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{row}">
                <el-button type="primary" size="small" @click="doAccept(row.id)">接单</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="我的配送任务">
          <div v-if="!myOrders.length" class="empty">暂无配送任务</div>
          <div v-for="o in myOrders" :key="o.id" class="order-row">
            <span>#{{ o.orderNo?.slice(-8) }}</span>
            <el-tag :type="statusTag(o.status)" size="small">{{ o.status }}</el-tag>
            <span class="price">&yen;{{ o.totalAmount }}</span>
            <span>{{ o.addressDetail }}</span>
            <div class="actions">
              <el-button v-if="o.status==='RIDER_ACCEPTED'" type="warning" size="small" @click="doStart(o.id)">开始配送</el-button>
              <el-button v-if="o.status==='DELIVERING'" type="success" size="small" @click="doConfirm(o.id)">确认送达</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableRiders, getOrdersByRider, riderAccept, startDelivery, confirmDelivered, getOrdersByMerchant } from '../api'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const riders = ref([])
const riderId = ref(null)
const myOrders = ref([])
const allPreparing = ref([])

const available = computed(() => allPreparing.value.filter(o => o.status === 'PREPARING' && !o.riderId))

const load = async () => {
  try {
    const [riderRes, merchantOrders] = await Promise.all([
      getAvailableRiders(), getOrdersByMerchant(1),
    ])
    riders.value = riderRes.data.data || []
    // 自动匹配当前登录用户对应的骑手
    if (!riderId.value) {
      const my = riders.value.find(r => r.userId === user.id)
      if (my) riderId.value = my.id
    }
    if (riderId.value) {
      const riderOrders = await getOrdersByRider(riderId.value)
      myOrders.value = riderOrders.data.data || []
    }
    allPreparing.value = (merchantOrders.data.data || []).filter(o =>
      ['PREPARING','RIDER_ACCEPTED','DELIVERING'].includes(o.status))
  } catch (_) {}
}
const doAccept = async (id) => {
  try { await riderAccept(id, riderId.value); ElMessage.success('已接单'); load() } catch (_) { ElMessage.error('操作失败') }
}
const doStart = async (id) => {
  try { await startDelivery(id, riderId.value); ElMessage.success('开始配送'); load() } catch (_) { ElMessage.error('操作失败') }
}
const doConfirm = async (id) => {
  try { await confirmDelivered(id, riderId.value); ElMessage.success('已送达'); load() } catch (_) { ElMessage.error('操作失败') }
}
const statusTag = (s) => ({ RIDER_ACCEPTED:'warning', DELIVERING:'', DELIVERED:'success' }[s] || 'info')

onMounted(load)
</script>

<style scoped>
.order-row { display:flex; align-items:center; gap:8px; padding:12px 0; border-bottom:1px solid #f0f0f0; font-size:13px; flex-wrap:wrap; }
.order-row :first-child { font-weight:600; }
.price { color:#e6a23c; font-weight:700; }
.actions { width:100%; margin-top:4px; }
.empty { text-align:center; color:#999; padding:40px 0; }
</style>
