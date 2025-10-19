export const getHeaderName = (sns: any) => {
  switch (sns) {
    case 'instagram':
      return 'Instagram'
    case 'youtube':
      return 'YouTube'
    case 'twitter':
      return 'X（Twitter）'
    case 'tiktok':
      return 'TikTok'
  }
}

export const roundNumber = (value: number, number: number) => {
  if (value) return parseFloat(value.toFixed(number))
  return 0
}

export const convertDate = (timestamp: number) => {
  const dateObject = new Date(timestamp)
  const month = (dateObject.getMonth() + 1).toString().padStart(2, '0')
  const day = dateObject.getDate().toString().padStart(2, '0')
  return `${month}/${day}`
}

export const convertTime = (timestamp: any) => {
  const dateObject = new Date(timestamp)
  const year = dateObject.getFullYear()
  const month = (dateObject.getMonth() + 1).toString().padStart(2, '0')
  const day = dateObject.getDate().toString().padStart(2, '0')
  return `${year}/${month}/${day}`
}

export const chartOption = {
  states: {
    normal: {
      filter: {
        type: 'none',
        value: 0,
      },
    },
    hover: {
      filter: {
        type: 'none',
      },
    },
    active: {
      allowMultipleDataPointsSelection: false,
      filter: {
        type: 'none',
      },
    },
  },
  fill: {
    colors: ['#ccdddd'],
    opacity: 1,
  },
  colors: ['#ccdddd', '#14a0a0'],
  plotOptions: {
    bar: {
      borderRadius: 0,
      columnWidth: '20%',
      colors: {
        ranges: [
          {
            from: 0,
            to: 0,
            color: undefined,
          },
        ],
        backgroundBarOpacity: 1,
        backgroundBarRadius: 0,
      },
      dataLabels: {
        position: 'top',
        maxItems: 100,
        hideOverflowingLabels: true,
        total: {
          enabled: false,
          formatter: undefined,
          offsetX: 0,
          offsetY: 0,
          style: {
            color: 'red',
            fontSize: '12px',
            fontFamily: undefined,
            fontWeight: 600,
          },
        },
      },
    },
  },
  chart: {
    zoom: {
      enabled: false,
    },
    toolbar: {
      show: false,
    },
    events: {
      click: undefined,
    },
    background: '#fff',
  },
 
  stroke: {
    show: true,
    colors: undefined,
    width: 2,
    dashArray: 0,
  },
  markers: {
    size: 4,
    colors: undefined,
    strokeColors: '#fff',
    strokeWidth: 0,
    strokeOpacity: 0.9,
    strokeDashArray: 0,
    fillOpacity: 1,
    onClick: undefined,
    onDblClick: undefined,
    showNullDataPoints: true,
  },
  dataLabels: {
    enabled: false,
    enabledOnSeries: [1],
    style: {
      fontSize: '25px',
      fontFamily: 'Noto Sans JP',
      fontWeight: 'normal',
      colors: undefined,
    },
    background: {
      enabled: true,
      borderWidth: 0,
    },
  },
}

export const defaultData = {
  createDate: null,
  instagram: {
    followerCount: null,
    engRate: null,
  },
  youtube: {
    followerCount: null,
    avgView: null,
  },
  twitter: {
    followerCount: null,
    engRate: null,
  },
  tiktok: {
    followerCount: null,
    engRate: null,
  },
}
