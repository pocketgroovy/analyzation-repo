(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator3Controller', ['$scope', 'blockUI', '$sessionStorage', 'calculatorResource', 'errorHandler',
        function ($scope, blockUI, $sessionStorage, calculatorResource, errorHandler) {
            var ctrl = this;
            ctrl.id = sessionStorage.getItem('id');
            ctrl.searchKey = sessionStorage.getItem('searchKey');
            ctrl.error = false;
            const WIKI_DEFAULT_LINK = "https://ja.wikipedia.org/wiki/";

            ctrl.validText = function () {
                if (ctrl.wikiUrl && ctrl.validJapanWikiUrl(ctrl.wikiUrl)) {
                    ctrl.wikiUrl = decodeURIComponent(ctrl.wikiUrl);
                    ctrl.error = false;
                } else {
                    ctrl.error = true;
                }
            }

            ctrl.validJapanWikiUrl = function (url) {
                if (url.length > WIKI_DEFAULT_LINK.length && url.substring(0, WIKI_DEFAULT_LINK.length) === WIKI_DEFAULT_LINK) {
                    return true;
                } else {
                    return false;
                }
            }

            ctrl.wikiUpdate = function () {
                if (ctrl.error === false) {
                    calculatorResource.wikiUpdate({wikiUrl: ctrl.wikiUrl, id: ctrl.id, searchKey: ctrl.searchKey}, function (data) {
                        if (data.error) {
                            ctrl.error = true;
                        } else {
                            sessionStorage.setItem('wikiInfo', JSON.stringify(data.wikiInfo));
                            sessionStorage.setItem('genreText', data.genreText);
                            location.pathname = 'calculator/4';
                        }
                    }, function (err) {
                        errorHandler.handle(err);
                    })
                }
            }

            ctrl.wikiUpdateWithoutLink = function () {
                calculatorResource.wikiUpdateWithoutLink({id: ctrl.id, searchKey: ctrl.searchKey}, function (data) {
                    sessionStorage.setItem('wikiInfo', JSON.stringify(data.wikiInfo));
                    sessionStorage.setItem('genreText', data.genreText);
                    location.pathname = 'calculator/5';
                }, function (err) {
                    errorHandler.handle(err);
                })
            }
        }
    ]);
})();