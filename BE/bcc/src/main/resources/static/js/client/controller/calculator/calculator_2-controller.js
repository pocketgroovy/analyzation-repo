(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator2Controller', ['$scope', 'blockUI', '$sessionStorage','calculatorResource','errorHandler',
        function ($scope, blockUI, $sessionStorage, calculatorResource, errorHandler) {
            var ctrl = this;
            ctrl.$storage = $sessionStorage;
            ctrl.id = sessionStorage.getItem('id');
            ctrl.searchKey = sessionStorage.getItem('searchKey');
            ctrl.error = false;
            ctrl.wikiUrl = "";

            calculatorResource.getWikiLink({id: ctrl.id, searchKey: ctrl.searchKey}, function (data) {
                if (data.error || !data.wikiUrl) {
                    ctrl.error = true;
                } else {
                    ctrl.wikiUrl = data.wikiUrl && data.wikiUrl != 99? data.wikiUrl : null;
                    ctrl.wikiName = decodeURIComponent(ctrl.wikiUrl.replace("https://ja.wikipedia.org/wiki/",""));
                }
            }, function (err) {
                errorHandler.handle(err);
            })

            ctrl.confirmWikiURL = function (confirm) {
                if (confirm) {
                    ctrl.wikiName = decodeURIComponent(ctrl.wikiUrl.replace("https://ja.wikipedia.org/wiki/",""));
                    if (ctrl.wikiName.trim()) {
                        calculatorResource.wikiAccept({id: ctrl.id, searchKey: ctrl.searchKey}, function (data) {
                            sessionStorage.setItem('wikiInfo', JSON.stringify(data.wikiInfo));
                            sessionStorage.setItem('genreText', data.genreText);
                            location.pathname = 'calculator/4';
                        }, function (err) {
                            errorHandler.handle(err);
                        })
                    } else {
                        calculatorResource.wikiUpdateWithoutLink({id: ctrl.id, searchKey: ctrl.searchKey}, function (data) {
                            sessionStorage.setItem('wikiInfo', JSON.stringify(data.wikiInfo));
                            sessionStorage.setItem('genreText', data.genreText);
                            location.pathname = 'calculator/5';
                        }, function (err) {
                            errorHandler.handle(err);
                        })
                    }
                } else {
                    location.pathname = 'calculator/3';
                }
            }
        }
    ]);
})();