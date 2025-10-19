(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.directive('bootstrapConfirmNotification', ['bootstrapModal', function (bootstrapModal) {
      return {
          restrict: 'A',
          scope: {
            bootstrapConfirmNotification:"&"
          },
          link: function(scope, element, attrs) {
              element.bind('click', function() {
                  bootstrapModal.confirmNotification(attrs.confirmMessage, attrs.confirmHeader).result.then(function() {
                      scope.bootstrapConfirmNotification();
                  }, function() {
                      //Modal dismissed
                  });
              });
          }
      }
  }]);
})();