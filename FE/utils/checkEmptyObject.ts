import _ from 'lodash'
function areAllPropertiesNotEmpty(obj: any) {
  for (var property in obj) {
    if (obj.hasOwnProperty(property)) {
      if (_.isEmpty(obj[property])) {
        return false
      }
    }
  }
  return true
}
export { areAllPropertiesNotEmpty }
