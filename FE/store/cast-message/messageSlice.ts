import { createSlice } from '@reduxjs/toolkit'

const messageSlice = createSlice({
  name: 'message',
  initialState: {},
  reducers: {
    setMessageData: (state: any, action: any) => {
      return { ...state, data: { ...action.payload } }
    },
    setMessageList: (state: any, action: any) => {
      return { ...state, list: { ...action.payload } }
    },
  },
})

export const { setMessageData, setMessageList } = messageSlice.actions

export default messageSlice.reducer
