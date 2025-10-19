import { createSlice } from '@reduxjs/toolkit'

const loadingSlice = createSlice({
  name: 'loading',
  initialState: 0,
  reducers: {
    loadingShow: (state: any) => {
      return state + 1
    },
    loadingHide: (state: any) => {
      return state - 1
    },
  },
})

export const { loadingShow, loadingHide } = loadingSlice.actions

export default loadingSlice.reducer
