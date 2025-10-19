import { useDispatch, useSelector } from 'react-redux'
import actions from '../store/message-detail/actions'

const useMessageDetail = () => {
  const dispatch = useDispatch()
  const messageDetailData = useSelector((state: any) => state?.messageDetail)

  const getListMessage = (params: any, onSuccess: Function, onError: Function) => {
    return dispatch(actions.getListMessage({ params, onSuccess, onError }))
  }
  const updateAcknowledgment = (params: any, onSuccess: Function, onError: Function) => {
    return dispatch(actions.updateAcknowledgment({ params, onSuccess, onError }))
  }
  const sendMessage = (params: any, onSuccess: Function, onError: Function) => {
    return dispatch(actions.sendMessage({ params, onSuccess, onError }))
  }
  const fetchDetailJob = (params: any, onSuccess: Function, onError: Function) => {
    return dispatch(actions.fetchDetailJob({ params, onSuccess, onError }))
  }

  return { messageDetailData, getListMessage, updateAcknowledgment, sendMessage, fetchDetailJob }
}

export default useMessageDetail
