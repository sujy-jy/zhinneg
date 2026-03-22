import request from './garbage'

/**
 * 挑战赛相关API
 */
export const challengeAPI = {
  /**
   * 获取进行中的挑战赛列表
   * @returns {Promise}
   */
  getActiveChallenges() {
    return request.get('/challenge/active')
  },

  /**
   * 获取所有挑战赛
   * @returns {Promise}
   */
  getAllChallenges() {
    return request.get('/challenge/list')
  },

  /**
   * 获取挑战赛详情
   * @param {number} challengeId 挑战赛ID
   * @returns {Promise}
   */
  getChallengeDetail(challengeId) {
    return request.get(`/challenge/${challengeId}`)
  },

  /**
   * 创建挑战赛（管理员）
   * @param {Object} challenge 挑战赛信息
   * @returns {Promise}
   */
  createChallenge(challenge) {
    return request.post('/challenge/create', challenge)
  },

  /**
   * 加入挑战赛
   * @param {number} challengeId 挑战赛ID
   * @param {number} userId 用户ID
   * @param {number} communityId 社区ID（社区赛时必填）
   * @returns {Promise}
   */
  joinChallenge(challengeId, userId, communityId = null) {
    return request.post(`/challenge/${challengeId}/join`, {
      userId,
      communityId
    })
  },

  /**
   * 检查是否已参与挑战赛
   * @param {number} challengeId 挑战赛ID
   * @param {number} userId 用户ID
   * @returns {Promise}
   */
  checkJoined(challengeId, userId) {
    return request.get(`/challenge/${challengeId}/check-joined`, {
      params: { userId }
    })
  },

  /**
   * 获取挑战赛题目列表
   * @param {number} challengeId 挑战赛ID
   * @returns {Promise}
   */
  getChallengeQuestions(challengeId) {
    return request.get(`/challenge/${challengeId}/questions`)
  },

  /**
   * 提交答案
   * @param {number} challengeId 挑战赛ID
   * @param {number} questionId 题目ID
   * @param {number} userId 用户ID
   * @param {string} userAnswer 用户答案
   * @param {number} answerTime 答题用时（秒）
   * @returns {Promise}
   */
  submitAnswer(challengeId, questionId, userId, userAnswer, answerTime = 0) {
    return request.post(`/challenge/${challengeId}/answer`, {
      questionId,
      userId,
      userAnswer,
      answerTime
    })
  },

  /**
   * 获取挑战赛排名
   * @param {number} challengeId 挑战赛ID
   * @param {number} limit 限制数量
   * @returns {Promise}
   */
  getChallengeRanking(challengeId, limit = 10) {
    return request.get(`/challenge/${challengeId}/ranking`, {
      params: { limit }
    })
  },

  /**
   * 获取社区排名
   * @param {number} challengeId 挑战赛ID
   * @returns {Promise}
   */
  getCommunityRanking(challengeId) {
    return request.get(`/challenge/${challengeId}/community-ranking`)
  },

  /**
   * 获取用户挑战赛成绩
   * @param {number} challengeId 挑战赛ID
   * @param {number} userId 用户ID
   * @returns {Promise}
   */
  getUserChallengeResult(challengeId, userId) {
    return request.get(`/challenge/${challengeId}/result`, {
      params: { userId }
    })
  },

  /**
   * 结束挑战赛（管理员）
   * @param {number} challengeId 挑战赛ID
   * @returns {Promise}
   */
  endChallenge(challengeId) {
    return request.post(`/challenge/${challengeId}/end`)
  },

  /**
   * 添加题目（管理员）
   * @param {number} challengeId 挑战赛ID
   * @param {Object} question 题目信息
   * @returns {Promise}
   */
  addQuestion(challengeId, question) {
    return request.post(`/challenge/${challengeId}/questions`, question)
  }
}
