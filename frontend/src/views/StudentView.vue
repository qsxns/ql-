<template>
  <div>
    <!-- 顶部操作栏 -->
    <el-card class="toolbar">
      <el-row :gutter="16" align="middle">
        <el-col :span="6">
          <el-input v-model="address" placeholder="配送地址，如：3号宿舍楼501" />
        </el-col>
        <el-col :span="4">
          <el-input v-model="remark" placeholder="备注（可选）" />
        </el-col>
        <el-col :span="3">
          <el-tag v-if="cart.length" type="warning">已选 {{ cart.length }} 件</el-tag>
        </el-col>
        <el-col :span="4">
          <el-button type="success" :disabled="!cart.length" @click="submitOrder">提交订单</el-button>
        </el-col>
        <el-col :span="3">
          <el-button @click="loadOrders">刷新订单</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 菜单 & 购物车 & 订单 三栏布局 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 菜单栏 -->
      <el-col :span="10">
        <el-card header="商家菜单">
          <el-collapse v-model="activeCategories">
            <el-collapse-item v-for="cat in menu" :key="cat.id" :title="cat.name" :name="cat.id">
              <div v-for="item in cat.items" :key="item.id" class="menu-item">
                <div class="menu-info">
                  <strong>{{ item.name }}</strong>
                  <p class="desc">{{ item.description }}</p>
                  <span class="price">&yen;{{ item.price }}</span>
                </div>
                <el-button type="primary" size="small" @click="addToCart(item)">+</el-button>
              </div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>

      <!-- 购物车 -->
      <el-col :span="6">
        <el-card header="购物车">
          <div v-if="!cart.length" class="empty">点击菜单右侧 + 添加商品</div>
          <div v-for="(c, i) in cart" :key="i" class="cart-item">
            <span>{{ c.name }}</span>
            <el-input-number v-model="c.quantity" :min="1" :max="10" size="small" controls-position="right" style="width:90px" />
            <span class="price">&yen;{{ (c.price * c.quantity).toFixed(1) }}</span>
            <el-button type="danger" size="small" :icon="Delete" circle @click="cart.splice(i,1)" />
          </div>
          <el-divider />
          <div class="total">合计: <strong>&yen;{{ total.toFixed(1) }}</strong></div>
        </el-card>
      </el-col>

      <!-- 订单列表 -->
      <el-col :span="8">
        <el-card header="我的订单">
          <div v-if="!orders.length" class="empty">暂无订单</div>
          <div v-for="o in orders" :key="o.id" class="order-card">
            <el-tag :type="statusType(o.status)" size="small">{{ o.status }}</el-tag>
            <span>#{{ o.orderNo?.slice(-6) }}</span>
            <span class="price">&yen;{{ o.totalAmount }}</span>
            <div class="order-time">{{ formatTime(o.createdAt) }}</div>
            <el-button v-if="canCancel(o.status)" type="danger" size="small" @click="doCancel(o.id)">取消</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { getMenu, getOrdersByUser, placeOrder, cancelOrder } from '../api'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const userId = user.id || 1
const address = ref('3号宿舍楼501')
const remark = ref('')
const menu = ref([])
const cart = ref([])
const orders = ref([])
const activeCategories = ref([])

const total = computed(() => cart.value.reduce((s, c) => s + c.price * c.quantity, 0))

const loadMenu = async () => {
  try { const res = await getMenu(1); menu.value = res.data.data || []; activeCategories.value = menu.value.map(c => c.id) } catch (_) {}
}
const loadOrders = async () => {
  try { const res = await getOrdersByUser(userId); orders.value = res.data.data || [] } catch (_) {}
}
const addToCart = (item) => {
  const exist = cart.value.find(c => c.menuItemId === item.id)
  if (exist) exist.quantity++
  else cart.value.push({ menuItemId: item.id, name: item.name, price: item.price, quantity: 1 })
}
const submitOrder = async () => {
  if (!address.value) return ElMessage.warning('请填写配送地址')
  try {
    const res = await placeOrder({
      userId: userId, merchantId: 1,
      addressDetail: address.value, remark: remark.value,
      items: cart.value.map(c => ({ menuItemId: c.menuItemId, quantity: c.quantity })),
    })
    if (res.data.code === 200) { ElMessage.success('下单成功!'); cart.value = []; loadOrders(); loadMenu() }
    else ElMessage.error(res.data.message)
  } catch (_) { ElMessage.error('下单失败') }
}
const doCancel = async (id) => {
  try {
    await cancelOrder(id, userId)
    ElMessage.success('已取消'); loadOrders(); loadMenu()
  } catch (_) { ElMessage.error('取消失败') }
}
const canCancel = (s) => ['PAID','MERCHANT_ACCEPTED','PREPARING'].includes(s)
const statusType = (s) => ({ PAID:'', MERCHANT_ACCEPTED:'warning', PREPARING:'warning', RIDER_ACCEPTED:'', DELIVERING:'', DELIVERED:'success', CANCELLED:'danger' }[s] || 'info')
const formatTime = (t) => t ? new Date(t).toLocaleString() : ''

onMounted(() => { loadMenu(); loadOrders() })
</script>

<style scoped>
.toolbar { margin-bottom: 0; }
.menu-item { display:flex; align-items:center; justify-content:space-between; padding: 10px 0; border-bottom:1px solid #eee; }
.menu-item:last-child { border-bottom:none; }
.menu-info strong { font-size:15px; }
.desc { color:#999; font-size:12px; margin:4px 0; }
.price { color:#e6a23c; font-weight:700; font-size:15px; }
.cart-item { display:flex; align-items:center; justify-content:space-between; padding:8px 0; border-bottom:1px solid #f0f0f0; gap:6px; font-size:13px; }
.cart-item :first-child { flex:1; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.total { text-align:right; font-size:16px; color:#e6a23c; }
.order-card { padding:10px 0; border-bottom:1px solid #f0f0f0; display:flex; align-items:center; gap:8px; flex-wrap:wrap; font-size:13px; }
.order-time { width:100%; color:#999; font-size:12px; }
.empty { text-align:center; color:#999; padding:40px 0; }
</style>
