(function(){
    'use strict';

    var module = angular.module('BijinApp');
    module.directive('htmlCompile', ['$compile', function ($compile) {
        return {
            restrict: 'E',
            scope: { 'htmlValue': '=' },
            link: function(scope, element) {
                var template = scope.htmlValue,
                    compiled = $compile(template)(scope);

                element.append(compiled);
            }
        };
    }]);
})();