import { createSlice, PayloadAction } from '@reduxjs/toolkit'

export interface CounterState {
  demo: {}
}

const initialState: CounterState = {
  demo: {},
}

export const counterSlice = createSlice({
  name: 'demo',
  initialState,
  reducers: {
    fetchDataDemo: () => {
      console.log('fetchDataDemo')
    },
    setDataDemo: (state, action: any) => {
      /**
       * do something with action
       */
      const data = action.payload
      return {
        ...state,
        demo: { ...data },
      }
    },
  },
})

export const { fetchDataDemo, setDataDemo } = counterSlice.actions

export default counterSlice.reducer
