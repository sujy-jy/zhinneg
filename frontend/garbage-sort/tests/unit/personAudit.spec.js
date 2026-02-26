import { mount } from '@vue/test-utils'
import PersonAuditManage from '@/views/PersonAuditManage.vue'
import { createStore } from 'vuex'
import ElementPlus from 'element-plus'

describe('PersonAuditManage.vue', () => {
  let store
  let actions

  beforeEach(() => {
    actions = {
      fetchPendingList: jest.fn(),
      fetchMembers: jest.fn(),
      fetchRooms: jest.fn(),
      auditMember: jest.fn()
    }
    store = createStore({
      modules: {
        personAudit: {
          namespaced: true,
          state: {
            pendingList: [],
            memberList: [],
            rooms: [],
            loading: false,
            pagination: { page: 1, size: 10, total: 0 }
          },
          mutations: {
            SET_PENDING_LIST: jest.fn(),
            SET_MEMBER_LIST: jest.fn(),
            SET_LOADING: jest.fn(),
            SET_ROOMS: jest.fn()
          },
          actions
        }
      }
    })
  })

  it('renders tabs correctly', () => {
    const wrapper = mount(PersonAuditManage, {
      global: {
        plugins: [store, ElementPlus],
        stubs: ['AuditTable', 'ResidentEditDrawer'] // Stub child components to simplify test
      }
    })
    // Expect "入住审核" tab to be present (text content depends on Element Plus rendering, usually simple check is enough)
    expect(wrapper.text()).toContain('入住审核')
    expect(wrapper.text()).toContain('住户管理')
  })

  it('calls fetchPendingList on mount', () => {
    mount(PersonAuditManage, {
      global: {
        plugins: [store, ElementPlus],
        stubs: ['AuditTable', 'ResidentEditDrawer']
      }
    })
    expect(actions.fetchPendingList).toHaveBeenCalled()
    expect(actions.fetchMembers).toHaveBeenCalled()
  })
})
