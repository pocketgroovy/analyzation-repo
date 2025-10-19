export const sagaActions = {
  SET_MESSAGE_DATA: 'SET_MESSAGE_DATA',

  FETCH_MESSAGE_DATA: 'FETCH_MESSAGE_DATA',
  FETCH_MESSAGE_LIST: 'FETCH_MESSAGE_LIST',
}

const getMessageData = (params: any) => {
  return { type: sagaActions.FETCH_MESSAGE_DATA, payload: params }
}
const getListMessage = (params: any) => {
  return { type: sagaActions.FETCH_MESSAGE_LIST, payload: params }
}

const actions = { getListMessage, getMessageData }
export default actions
