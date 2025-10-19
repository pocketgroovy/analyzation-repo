/* @preserve
 *
 * angular-bootstrap-file
 * https://github.com/itslenny/angular-bootstrap-file-field
 *
 * Version: 0.1.3 - 02/21/2015
 * License: MIT
 * http://opensource.org/licenses/mit-license.php
 */
(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.directive('bootstrapFileField', ['_', function (_) {
        return {
            require: 'ngModel',
            restrict: 'E',
            link: function (scope, element, attrs, ngModel) {
                //set default bootstrap class
                if (!attrs.class && !attrs.ngClass) {
                    element.addClass('btn');
                }

                var maxSize = attrs.maxSize ? parseInt(attrs.maxSize) : 1024 * 1024; // default 1M
                var contentTypes = attrs.contentTypes ? attrs.contentTypes.split(',') : undefined;
                var fileField = element.find('input');

                fileField.bind('change', function (event) {
                    scope.$evalAsync(function () {
                        var file = event.target.files[0];
                        if (file === undefined) return;
                        var fileType = file.type.replace(/image\//, "") || file.name.split('.').slice(-1)[0];
                        ngModel.$setValidity("maxSize", maxSize >= file.size);
                        ngModel.$setValidity("contentTypes", _.contains(contentTypes, fileType));
                        ngModel.$setViewValue(file);
                        if (attrs.preview) {
                            var reader = new FileReader();
                            reader.onload = function (e) {
                                scope.$evalAsync(function () {
                                    // scope[attrs.preview] = e.target.result;
                                    if(contentTypes.indexOf(fileType) >= 0){
                                        var dataurl = "data:image/" + file.name.split('.').slice(-1)[0] + ";base64," + e.target.result.split(',')[1];
                                    }else{
                                        var dataurl = null;
                                    }
                                    scope[attrs.preview] = dataurl;
                                    file.preview = dataurl;
                                });
                            };
                            reader.readAsDataURL(file);
                        }
                    });
                });
                fileField.bind('click', function (e) {
                    e.stopPropagation();
                });
                element.bind('click', function (e) {
                    e.preventDefault();
                    fileField[0].click()
                });
            },
            template: '<label><ng-transclude></ng-transclude></label>',
            replace: true,
            transclude: true
        };
    }]);
})();
