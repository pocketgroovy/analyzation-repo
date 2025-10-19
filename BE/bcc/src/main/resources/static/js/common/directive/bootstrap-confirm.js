(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('bootstrapConfirm', ['bootstrapModal', function (bootstrapModal) {
        return {
            restrict: 'A',
            scope: {
                bootstrapConfirm:"&"
            },
            link: function(scope, element, attrs) {
                element.bind('click', function() {
                    bootstrapModal.confirm(attrs.confirmMessage, attrs.confirmHeader).result.then(function() {
                        scope.bootstrapConfirm();
                    }, function() {
                        //Modal dismissed
                    });
                });
            }
        }
    }]);
})();