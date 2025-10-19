export const sagaActions = {
  FETCH_CAST_DATA: 'FETCH_CAST_DATA',
  FETCH_CAST_LIST: 'FETCH_CAST_LIST',
}

const getCastData = (params: any) => {
  return { type: sagaActions.FETCH_CAST_DATA, payload: params }
}
const getListCast = (params: any) => {
  return { type: sagaActions.FETCH_CAST_LIST, payload: params }
}

const actions = { getListCast, getCastData }
export default actions
