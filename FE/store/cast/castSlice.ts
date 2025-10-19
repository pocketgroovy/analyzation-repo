import { createSlice } from '@reduxjs/toolkit'

const castSlice = createSlice({
  name: 'cast',
  initialState: {},
  reducers: {
    setCastData: (state: any, action: any) => {
      return { ...state, data: { ...action.payload } }
    },
    setCastList: (state: any, action: any) => {
      return { ...state, list: { ...action.payload } }
    },
  },
})

export const { setCastData, setCastList } = castSlice.actions

export default castSlice.reducer
