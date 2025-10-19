import { Box } from '@mui/material'
import { ReactNode, UIEvent, useEffect, useRef } from 'react'

export type TWrapperLazyLoadProps = {
  showLoading?: boolean
  children?: ReactNode
  resetScrollToTop?: boolean
  resetScrollToBottom?: boolean
  onResetScrollSuccess?: () => void
  onTop?: () => void
  onEnd?: () => void
  onScroll?: (e: UIEvent<HTMLDivElement>) => void
}

const WrapperLazyLoad = ({
  showLoading,
  children,
  resetScrollToBottom,
  resetScrollToTop,
  onTop,
  onEnd,
  onScroll,
  onResetScrollSuccess,
}: TWrapperLazyLoadProps) => {
  const wrapperLazyLoadRef = useRef<HTMLDivElement>(null)

  const onScrollEnd = (e: UIEvent<HTMLDivElement>) => {
    onScroll?.(e)
    const element = e.currentTarget
    const isScrollEndOfElment = Math.round(element.scrollTop + element.clientHeight) >= element.scrollHeight

    if (element.scrollTop === 0) onTop?.()
    if (isScrollEndOfElment && !resetScrollToTop) onEnd?.()
  }

  useEffect(() => {
    if (resetScrollToTop && wrapperLazyLoadRef?.current) {
      wrapperLazyLoadRef?.current?.scrollTo(0, 0)
      onResetScrollSuccess?.()
    }
  }, [resetScrollToTop, onResetScrollSuccess])

  useEffect(() => {
    if (resetScrollToBottom && wrapperLazyLoadRef?.current) {
      const domWrapperLazyLoad = wrapperLazyLoadRef?.current
      if (domWrapperLazyLoad) {
        wrapperLazyLoadRef.current.scrollTop = wrapperLazyLoadRef.current.scrollHeight
      }
      onResetScrollSuccess?.()
    }
  }, [resetScrollToBottom, onResetScrollSuccess])

  // useEffect(() => {
  //   const current = wrapperLazyLoadRef?.current
  //   if (current) {
  //     const isScrollEndOfElment = Math.round(current.scrollTop + current.clientHeight) >= current.scrollHeight
  //     isScrollEndOfElment && onEnd?.()
  //   }
  // }, [onEnd])
  return (
    <Box
      ref={wrapperLazyLoadRef}
      onScroll={onScrollEnd}
      sx={{ overflowX: 'hidden', overflowY: 'auto', maxHeight: '100%', height: '100%' }}
    >
      {children}
      {showLoading && <Box>Loading</Box>}
    </Box>
  )
}

export default WrapperLazyLoad
