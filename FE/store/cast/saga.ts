import { put, takeLatest } from 'redux-saga/effects'
import { sagaActions } from './actions'
import api from '../../services/castResource'
import { setCastData, setCastList } from './castSlice'
import { loadingHide, loadingShow } from '../loading/loadingSlice'

export function* fetchCastData(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())

    const res: any = yield api.fetchCastData(params)

    yield put(setCastData(res?.data))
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

export function* fetchCastList(action: any): Generator {
  const { params, onSuccess, onError } = action?.payload
  try {
    yield put(loadingShow())
    const res: any = yield api.fetchCastList(params)

    yield put(setCastList(res?.data))
    yield put(loadingHide())

    if (onSuccess) onSuccess(res?.data)
  } catch (e) {
    onError()
    yield put(loadingHide())
  }
}

export default function* rootSaga() {
  yield takeLatest(sagaActions.FETCH_CAST_DATA, fetchCastData)
  yield takeLatest(sagaActions.FETCH_CAST_LIST, fetchCastList)
}
