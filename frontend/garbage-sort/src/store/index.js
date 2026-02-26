import { createStore } from 'vuex'
import personAudit from './modules/personAudit'

export default createStore({
  modules: {
    personAudit
  }
})
