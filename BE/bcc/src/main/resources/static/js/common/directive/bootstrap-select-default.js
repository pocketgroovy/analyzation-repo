(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('bootstrapSelectDefault', ['$compile', function ($compile) {
        return {
            replace : true,
            scope : false,
            restrict: 'EA',
            link: function($scope, $element, $attrs){
                //TODO: bootstrap_selectにデフォルトテキスト追加要素
                var unique = $attrs.id || 'bootstrap_select_' + Math.random().toString(36).slice(-8);
                $attrs.defaultText = $attrs.defaultText || '';
                var DOM = angular.element(
                    "<div class=\"input-group btn-group " + $attrs.class + "\" dropdown=\"\" is-open=\"status.isopen_" + unique + "\" ng-init=\"" + $attrs.ngInit + "\">" +
                    "<a id=\"" + unique + "\" type=\"button\" class=\"btn btn-primary\" dropdown-toggle=\"\" ng-disabled=\"disabled\" style=\"text-align:right; width: 100%\">" +
                    "<div style=\"float:left\" >{{!!" + $attrs.bootstrapSelectOptions + "[" + $attrs.ngModel + "] ? " + $attrs.bootstrapSelectOptions + "[" + $attrs.ngModel + "] : \""+ $attrs.defaultText + "\" }}</div><span class=\"caret\" style=\"text-align:right\"></span></a>" +
                    "<ul class=\"dropdown-menu\" role=\"menu\" aria-labelledby=\"" + unique + "\">" +
                    "<li role=\"menuitem\" ><a ng-click=\"" + $attrs.ngModel + " = null; ctrl.change();" + $attrs.bootstrapSelectChange + "\">"+$attrs.defaultText+"</a></li>" +
                    "<li role=\"menuitem\" ng-repeat=\"(key, value) in " + $attrs.bootstrapSelectOptions + "\"><a ng-click=\"" + $attrs.ngModel + " = key; ctrl.change();" + $attrs.bootstrapSelectChange + "\">{{value}}</a></li></ul></div>"
                    );
                var $e =$compile(DOM)($scope);
                $element.replaceWith($e);
            }
        }
    }]);
})();
