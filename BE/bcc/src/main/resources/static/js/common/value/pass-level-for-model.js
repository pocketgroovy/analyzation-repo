(function(){
    'use strict';

  var app = angular.module('BijinApp');
    app.value('passLevel',  
                {
                   0 : "entry",
                   1 : "beginner",
                   2 : "regular",
                   3 : "premium"
                });
})();