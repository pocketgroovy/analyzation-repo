(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.filter('stringReplace', ['_',function(_) {
      return function(input, replaceArray) {
        _.forEach(replaceArray, function(obj){ input = input.replace(obj.search, obj.replace)});
        return input;
      };
    }]);
})();