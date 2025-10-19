import { useDispatch, useSelector } from 'react-redux'
import actions from '../store/cast-message/actions'

const useMessage = () => {
  const dispatch = useDispatch()
  const messageData = useSelector((state: any) => state?.message)

  const getMessageData = (params: any, onSuccess: Function, onError: Function) => {
    dispatch(actions.getMessageData({ params, onSuccess, onError }))
  }

  const getListMessage = (params: any, onSuccess: Function, onError: Function) => {
    dispatch(actions.getListMessage({ params, onSuccess, onError }))
  }

  return { messageData, getMessageData, getListMessage }
}

export default useMessage
