(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('bootstrapMessageConfirm', ['bootstrapModal', function (bootstrapModal) {
        return {
            restrict: 'A',
            scope: {
                bootstrapMessageConfirm:"&"
            },
            link: function(scope, element, attrs) {
                element.bind('click', function() {
                    bootstrapModal.messageConfirm(attrs.confirmMessage, attrs.confirmHeader).result.then(function() {
                        scope.bootstrapMessageConfirm();
                    }, function() {
                        //Modal dismissed
                    });
                });
            }
        }
    }]);
})();