(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('validDate', function() {
        return {
          require: 'ngModel',
          link: function(scope, element, attrs, ngModelCtrl) {
            if(!ngModelCtrl) {
              return; 
            }

            var nowDate = new Date();
            var yesterdayDate = moment(nowDate - 86400000)._d;

            ngModelCtrl.$parsers.push(function(val) {
                if(val){
                    if(val > yesterdayDate){
                        ngModelCtrl.$setValidity("oldDate", true);
                        return val;
                    }else{
                        ngModelCtrl.$setValidity("oldDate", false);
                        return val;
                    }
                }else{
                  ngModelCtrl.$setValidity("oldDate", true);
                  return val;
                }
            });

            element.bind('keypress', function(event) {
              if(event.keyCode === 32) {
                event.preventDefault();
              }
            });
          }
        };
      });
})();
