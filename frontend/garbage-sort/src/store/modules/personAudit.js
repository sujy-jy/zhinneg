import { personAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

const unwrapResponseData = (payload) => {
  if (!payload || typeof payload !== 'object') return payload
  if (Array.isArray(payload)) return payload
  if ('content' in payload || 'totalElements' in payload) return payload
  if ('records' in payload) return payload
  if ('data' in payload) return payload.data
  return payload
}

const normalizeList = (payload) => {
  const data = unwrapResponseData(payload)
  if (Array.isArray(data)) return data
  if (data && Array.isArray(data.content)) return data.content
  if (data && Array.isArray(data.records)) return data.records
  return []
}

const normalizePage = (payload) => {
  const data = unwrapResponseData(payload)
  if (Array.isArray(data)) {
    return { content: data, totalElements: data.length }
  }
  if (data && Array.isArray(data.content)) {
    const totalElements = Number(data.totalElements ?? data.total ?? data.content.length) || 0
    return { content: data.content, totalElements }
  }
  if (data && Array.isArray(data.records)) {
    const totalElements = Number(data.total ?? data.totalElements ?? data.records.length) || 0
    return { content: data.records, totalElements }
  }
  return { content: [], totalElements: 0 }
}

const state = {
  pendingList: [],
  memberList: [],
  rooms: [],
  loading: false,
  pagination: {
    page: 1,
    size: 10,
    total: 0
  }
}

const mutations = {
  SET_PENDING_LIST(state, payload) {
    state.pendingList = normalizeList(payload)
  },
  SET_MEMBER_LIST(state, payload) {
    const { content, totalElements } = normalizePage(payload)
    state.memberList = content
    state.pagination.total = totalElements
  },
  SET_ROOMS(state, payload) {
    state.rooms = normalizeList(payload)
  },
  SET_LOADING(state, loading) {
    state.loading = loading
  },
  SET_PAGE(state, page) {
    state.pagination.page = page
  }
}

const actions = {
  async fetchPendingList({ commit }, communityId) {
    commit('SET_LOADING', true)
    try {
      const res = await personAPI.getPendingMembers(communityId)
      commit('SET_PENDING_LIST', res.data)
    } catch (error) {
      console.error(error)
      ElMessage.error('获取待审核列表失败')
    } finally {
      commit('SET_LOADING', false)
    }
  },

  async fetchMembers({ commit, state }, { communityId, params }) {
    commit('SET_LOADING', true)
    try {
      const res = await personAPI.getMembers(communityId, {
        page: state.pagination.page - 1,
        size: state.pagination.size,
        ...params
      })
      commit('SET_MEMBER_LIST', res.data)
    } catch (error) {
      console.error(error)
      ElMessage.error('获取成员列表失败')
    } finally {
      commit('SET_LOADING', false)
    }
  },
  
  async fetchRooms({ commit }, { communityId, status }) {
    try {
      const res = await personAPI.getRooms(communityId, status)
      commit('SET_ROOMS', res.data)
    } catch (error) {
      console.error(error)
    }
  },

  async auditMember({ dispatch }, { data, communityId }) {
    try {
      await personAPI.auditMember(data)
      ElMessage.success(data.approved ? '审核通过' : '已驳回')
      dispatch('fetchPendingList', communityId)
    } catch (error) {
      console.error(error)
      ElMessage.error('操作失败')
      throw error
    }
  },

  async updateMember({ dispatch }, { data, communityId, params }) {
    try {
      await personAPI.updateMember(data)
      ElMessage.success('更新成功')
      dispatch('fetchMembers', { communityId, params })
    } catch (error) {
      ElMessage.error('更新失败')
      throw error
    }
  },
  
  async changeRoom({ dispatch }, { data, communityId, params }) {
    try {
      await personAPI.changeRoom(data)
      ElMessage.success('换房成功')
      dispatch('fetchMembers', { communityId, params })
    } catch (error) {
      ElMessage.error('换房失败: ' + (error.response?.data?.message || error.message))
      throw error
    }
  },
  
  async checkOut({ dispatch }, { data, communityId, params }) {
    try {
      await personAPI.checkOut(data)
      ElMessage.success('退房成功')
      dispatch('fetchMembers', { communityId, params })
    } catch (error) {
      ElMessage.error('退房失败')
      throw error
    }
  },
  
  async freezeMember({ dispatch }, { data, communityId, params }) {
    try {
      await personAPI.freezeMember(data)
      ElMessage.success(data.freeze ? '已冻结' : '已解冻')
      dispatch('fetchMembers', { communityId, params })
    } catch (error) {
      ElMessage.error('操作失败')
      throw error
    }
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
