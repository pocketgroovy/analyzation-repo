export const conTentType = [
  'application/pdf',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  'application/msword',
  'application/vnd.ms-excel',
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  'application/vnd.ms-powerpoint',
  'application/vnd.openxmlformats-officedocument.presentationml.presentation',
  'application/zip',
]
const isPdf = function (file: any) {
  // check object
  if (file == null) {
    return false
  } else if (typeof file === 'object') {
    if ('type' in file) {
      return checkContentType(file)
    } else if ('name' in file) {
      return isPdfByName(file.name)
    } else {
      return false
    }
  } else if (typeof file === 'string') {
    return isPdfByName(file)
  } else {
    return false
  }
}

const isPicture = function (fileName: string) {
  if (fileName === null) {
    return false
  }

  var type = fileName.split('.')
  var prefix = type[type.length - 1].toLowerCase()
  if (prefix.match(/jpe?g|png|gif/)) {
    return true
  } else {
    return false
  }
}

const checkContentType = function (file: any) {
  var fileToLowerCase = file.type.toLowerCase()
  if (conTentType.includes(fileToLowerCase)) {
    return true
  }

  return false
}

const isNull = function (fileName: string) {
  return fileName === null ? true : false
}

const isPdfByName = function (fileName: string) {
  var type = fileName.split('.')
  var prefix = type[type.length - 1].toLowerCase()
  return checkFile(prefix)
}

const checkFile = function (prefix: any) {
  const extention = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'pdf', 'txt', 'zip']
  if (extention.includes(prefix)) {
    return true
  }

  return false
}

const validateFile = function (file: any) {
  const extentionImg = ['png', 'jpg', 'jpeg', 'gif', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'pdf', 'txt', 'zip']
  if (!file) {
    return true
  }
  var fileExtension = file.name.split('.').pop().toLowerCase()
  var fileSize = file.size

  if (extentionImg.includes(fileExtension) && fileSize <= 10485760) {
    return true
  }

  return false
}

export { isPdf, validateFile, checkFile, isPdfByName, isNull, checkContentType, isPicture }
