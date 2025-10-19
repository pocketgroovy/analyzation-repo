import { put, takeEvery, takeLatest } from 'redux-saga/effects'
import { sagaActions } from './actions'
import api from '../../services/message-detail'
import { setMessageData, setMessageJobDetail } from './messageDetailSlice'
import { loadingHide, loadingShow } from '../loading/loadingSlice'

export function* fetchMessageData(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.fetchListMessage(params)

    yield put(setMessageData(res?.data))
    yield put(loadingHide())
  } catch (e) {
    yield put(loadingHide())
  }
}
export function* updateAcknowledgment(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.updateAcknowledgment(params)

    yield put(setMessageData(res?.data))
    yield put(loadingHide())
    if (onSuccess) {
      onSuccess(res?.data)
    }
  } catch (e) {
    yield put(loadingHide())
    if (onError) {
      onError()
    }
  }
}
export function* sendMessage(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.sendMessage(params)

    yield put(loadingHide())
    if (onSuccess) {
      onSuccess(res?.data)
    }
  } catch (e) {
    yield put(loadingHide())
    if (onError) {
      onError()
    }
  }
}
export function* fetchDetailJob(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.fetchDetailJob(params)

    yield put(loadingHide())
    yield put(setMessageJobDetail(res?.data))

    if (onSuccess) {
      onSuccess(res?.data)
    }
  } catch (e) {
    yield put(loadingHide())
    if (onError) {
      onError()
    }
  }
}

export default function* rootSaga() {
  yield takeLatest(sagaActions.FETCH_MESSAGE_DATA, fetchMessageData)
  yield takeLatest(sagaActions.UPDATE_KNOWLED, updateAcknowledgment)
  yield takeLatest(sagaActions.SEND_MESSAGE, sendMessage)
  yield takeLatest(sagaActions.FETCH_DETAIL_JOB, fetchDetailJob)
}
