import { all, fork } from 'redux-saga/effects'
import todoSaga from './todoSaga/sagas'
import messageSaga from './cast-message/saga'
import messageDetail from './message-detail/saga'
import castSaga from './cast/saga'


function* rootSaga() {
  yield all([fork(todoSaga), fork(messageSaga), fork(messageDetail), fork(castSaga)])
}

export default rootSaga
