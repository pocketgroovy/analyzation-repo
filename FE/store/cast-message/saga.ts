import { put, takeLatest } from 'redux-saga/effects'
import { sagaActions } from './actions'
import api from '../../services/cast-message'
import { setMessageData, setMessageList } from './messageSlice'
import { loadingHide, loadingShow } from '../loading/loadingSlice'

export function* fetchMessageData(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.fetchMessageData(params)

    yield put(setMessageData(res?.data))
    yield put(loadingHide())

    if (onSuccess) {
      onSuccess(res?.data)
    }
  } catch (e) {
    console.log(e)

    if (onError) {
      onError()
    }
    yield put(loadingHide())
  }
}

export function* fetchMessageList(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())
    const res: any = yield api.fetchMessageList(params)

    yield put(setMessageList(res?.data))
    yield put(loadingHide())

    if (onSuccess) onSuccess(res?.data)
  } catch (e) {
    onError()
    yield put(loadingHide())
  }
}

export default function* rootSaga() {
  yield takeLatest(sagaActions.FETCH_MESSAGE_DATA, fetchMessageData)
  yield takeLatest(sagaActions.FETCH_MESSAGE_LIST, fetchMessageList)
}
