import { useDispatch, useSelector } from 'react-redux'
import actions from '../store/cast/actions'

const useCast = () => {
  const dispatch = useDispatch()
  const castData = useSelector((state: any) => state.cast.data)

  const getCastData = (params: any, onSuccess: Function, onError: Function) => {
    dispatch(actions.getCastData({ params, onSuccess, onError }))
  }

  const getListCast = (params: any, onSuccess: Function, onError: Function) => {
    dispatch(actions.getListCast({ params, onSuccess, onError }))
  }

  return { castData, getCastData, getListCast }
}

export default useCast
