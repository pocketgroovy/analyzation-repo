import { ReactNode } from 'react'
import * as carousel from 'react-responsive-carousel'

declare module 'react-responsive-carousel' {
  export interface CarouselProps {
    renderArrowPrev: (onClickHandler: () => void, hasPrev: boolean, label: string) => ReactNode
  }
}
declare global {
  interface Window {
    SpsvApi: any;
  }
}
