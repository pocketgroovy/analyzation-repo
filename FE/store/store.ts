import { Action, configureStore, ThunkAction } from '@reduxjs/toolkit'
import createSagaMiddleware from 'redux-saga'
import counterReducer from './todoSaga/counterSlice'
import messageReducer from './cast-message/messageSlice'
import castReducer from './cast/castSlice'
import messageDetailReducer from './message-detail/messageDetailSlice'
import loadingReducer from './loading/loadingSlice'
import rootSaga from './rootSaga'

const sagaMiddleWare = createSagaMiddleware()

export const store = configureStore({
  reducer: {
    demo: counterReducer,
    message: messageReducer,
    messageDetail: messageDetailReducer,
    loading: loadingReducer,
    cast: castReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: false,
    }).concat(sagaMiddleWare),
})
sagaMiddleWare.run(rootSaga)

export type AppDispatch = typeof store.dispatch
export type RootState = ReturnType<typeof store.getState>
export type AppThunk<ReturnType = void> = ThunkAction<ReturnType, RootState, unknown, Action<string>>
