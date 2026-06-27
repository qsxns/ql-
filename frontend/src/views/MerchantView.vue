<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="14">
        <el-card header="待处理订单">
          <div v-if="!pending.length" class="empty">暂无待处理订单</div>
          <el-table :data="pending" stripe>
            <el-table-column label="订单号" width="110">
              <template #default="{row}">#{{ row.orderNo?.slice(-8) }}</template>
            </el-table-column>
            <el-table-column prop="addressDetail" label="地址" width="160" />
            <el-table-column label="金额" width="80">
              <template #default="{row}">&yen;{{ row.totalAmount }}</template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" width="100" />
            <el-table-column label="状态" width="130">
              <template #default="{row}"><el-tag :type="statusTag(row.status)" size="small">{{ row.status }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{row}">
                <el-button v-if="row.status==='PAID'" type="primary" size="small" @click="doAccept(row.id)">接单</el-button>
                <el-button v-if="row.status==='MERCHANT_ACCEPTED'" type="warning" size="small" @click="doPrepare(row.id)">备餐完成</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card header="所有订单">
          <div v-for="o in allOrders" :key="o.id" class="order-row">
            <span>#{{ o.orderNo?.slice(-8) }}</span>
            <el-tag :type="statusTag(o.status)" size="small">{{ o.status }}</el-tag>
            <span class="price">&yen;{{ o.totalAmount }}</span>
            <span class="time">{{ formatTime(o.createdAt) }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrdersByMerchant, merchantAccept, merchantPrepare } from '../api'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const merchantId = ref(1)

const allOrders = ref([])
const pending = computed(() => allOrders.value.filter(o => ['PAID','MERCHANT_ACCEPTED'].includes(o.status)))

const load = async () => {
  try { const res = await getOrdersByMerchant(merchantId.value); allOrders.value = res.data.data || [] } catch (_) {}
}
const doAccept = async (id) => {
  try { await merchantAccept(id); ElMessage.success('已接单'); load() } catch (_) { ElMessage.error('操作失败') }
}
const doPrepare = async (id) => {
  try { await merchantPrepare(id); ElMessage.success('备餐完成'); load() } catch (_) { ElMessage.error('操作失败') }
}
const statusTag = (s) => ({ PAID:'danger', MERCHANT_ACCEPTED:'warning', PREPARING:'', RIDER_ACCEPTED:'', DELIVERING:'', DELIVERED:'success', CANCELLED:'info' }[s] || 'info')
const formatTime = (t) => t ? new Date(t).toLocaleString() : ''

onMounted(load)
</script>

<style scoped>
.order-row { display:flex; align-items:center; gap:8px; padding:10px 0; border-bottom:1px solid #f0f0f0; font-size:13px; }
.order-row :first-child { font-weight:600; }
.price { color:#e6a23c; font-weight:700; }
.time { color:#999; font-size:12px; margin-left:auto; }
.empty { text-align:center; color:#999; padding:40px 0; }
</style>
