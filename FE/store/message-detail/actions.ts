export const sagaActions = {
  FETCH_MESSAGE_DATA: 'messageDetail/FETCH_MESSAGE_DATA',
  UPDATE_KNOWLED: 'messageDetail/UPDATE_KNOWLED',
  SEND_MESSAGE: 'messageDetail/SEND_MESSAGE',
  FETCH_DETAIL_JOB: 'messageDetail/FETCH_DETAIL_JOB',
}

const getListMessage = (params: any) => {
  return { type: sagaActions.FETCH_MESSAGE_DATA, payload: params }
}
const updateAcknowledgment = (params: any) => {
  return { type: sagaActions.UPDATE_KNOWLED, payload: params }
}
const sendMessage = (params: any) => ({ type: sagaActions.SEND_MESSAGE, payload: params })
const fetchDetailJob = (params: any) => ({ type: sagaActions.FETCH_DETAIL_JOB, payload: params })

const actions = { getListMessage, updateAcknowledgment, sendMessage, fetchDetailJob }
export default actions
