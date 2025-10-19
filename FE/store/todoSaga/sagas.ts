import { takeLatest, put, call } from 'redux-saga/effects';
import { fetchDataDemo, setDataDemo } from './counterSlice';
import { requestGetDemoData } from '../../api/getDemo';

export function* todoList(action: any): Generator {
  try {
    const response: any = yield call(requestGetDemoData);
    const { data } = response;
    yield put(setDataDemo({ ...data }));
  } catch (error) {}
}

export default function* settingSaga() {
  yield takeLatest(fetchDataDemo.type, todoList);
}
