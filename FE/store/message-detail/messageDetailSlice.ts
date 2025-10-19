import { createSlice } from '@reduxjs/toolkit'

const messageSlice = createSlice({
  name: 'messageDetail',
  initialState: { list: [], detailJob: {} },
  reducers: {
    setMessageData: (state: any, action: any) => {
      return { ...state, list: action?.payload }
    },
    setMessageJobDetail: (state: any, action: any) => {
      return { ...state, detailJob: action?.payload }
    },
  },
})

export const { setMessageData, setMessageJobDetail } = messageSlice.actions

export default messageSlice.reducer
