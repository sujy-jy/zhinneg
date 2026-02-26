import { personAPI } from '@/api/garbage'
import { ElMessage } from 'element-plus'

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
  SET_PENDING_LIST(state, list) {
    state.pendingList = list
  },
  SET_MEMBER_LIST(state, { content, totalElements }) {
    state.memberList = content
    state.pagination.total = totalElements
  },
  SET_ROOMS(state, rooms) {
    state.rooms = rooms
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
      // Pending list usually not paginated in this simple implementation, or handled separately
      // The service returned map with content
      commit('SET_PENDING_LIST', res.data.content || [])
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
