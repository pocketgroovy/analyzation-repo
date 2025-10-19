(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceClientHeaderController',["$scope", "$modal", "$rootScope", "$window", 'castCategoryGenreValue', 'clientResource', 'allianceResource',
        function($scope, $modal, $rootScope, $window, castCategoryGenreValue, clientResource, allianceResource) {

            var ctrl = this;

            this.castCategoryGenre = castCategoryGenreValue;

            /**
             * キーワードサーチ
             * @param keyword
             */

            function getCurrentPageSubdomain() {
                const hostname = window.location.hostname;

                const parts = hostname.split('.');

                if (parts.length > 2 || (parts.includes("localhost") && parts.length >= 2)) {
                    return parts[0];
                }

                return '';
            }

            ctrl.subdomain = getCurrentPageSubdomain();

            this.redirectLink = function(link) {
                var linkHref = $window.location.pathname;
                var param = $window.location.search;
                if(linkHref === ("/client/cast-offer") || linkHref.includes("/client/cast-offer/2/") || linkHref.includes("/client/cast-offer/1/")
                || linkHref.includes("/client/cast-offer/3/") || linkHref === ("/client/recruitment/")
                || linkHref.includes("/client/recruitment/1/") || linkHref.includes("/client/recruitment/2/")
                || ($window.location.href.includes("/client/recruitment/") && param === "?mode=edit")
                || linkHref.includes("/client/recruitment/3/")) {
                    $modal.open({
                        templateUrl: 'redirect_confirm_modal',
                        controller: function ($scope, $modalInstance) {
                            $scope.ok = function () {
                                // キーワード検索フォームに値が入力されているか判定
                                $window.location.href = link;
                            };
    
                            $scope.close = function () {
                                $modalInstance.close();
                            };
                        },
                        size: 'md'
                    })
                } else {
                    $window.location.href = link;
                }
            }

            this.searchCastByWord = function(isLogin) {
                var linkHref = $window.location.pathname;
                ctrl.word = this.keyword;
                var param = $window.location.search;
                if(linkHref === ("/client/cast-offer") || linkHref.includes("/client/cast-offer/2/") || linkHref.includes("/client/cast-offer/1/")
                || linkHref.includes("/client/cast-offer/3/") || linkHref === ("/client/recruitment/")
                || linkHref.includes("/client/recruitment/1/") || linkHref.includes("/client/recruitment/2/")
                || ($window.location.href.includes("/client/recruitment/") && param === "?mode=edit")
                || isLogin && linkHref.includes("/client/recruitment/3/")) {
                    $modal.open({
                        templateUrl: 'redirect_confirm_modal',
                        controller: function ($scope, $modalInstance) {
                            $scope.ok = function () {
                                // キーワード検索フォームに値が入力されているか判定
                                var path = "";
                                path = "/client/cast/search";
                                if (this.keyword != "" && this.keyword !== void 0) {
                                    path = path + "?word=" + this.keyword;
                                }

                                $window.location.href = path;
                            };
    
                            $scope.close = function () {
                                $modalInstance.close();
                            };
                        },
                        size: 'md'
                    })
                } else {
                // キーワード検索フォームに値が入力されているか判定
                    var path = "";
                    path = "/client/cast/search";
                    if (this.keyword != "" && this.keyword !== void 0) {
                        path = path + "?word=" + this.keyword;
                    }

                    $window.location.href = path;
                }
            }

            /**
             * Client取得
             */
            this.getClient = function() {
                clientResource.getClientHeaderInfo({},
                    function (data) {
                        ctrl.client = data;
                    })
            }, function (err) {
                errorHandler.handle(err);
            };

            /**
             * Alliance取得
             */
            this.getAlliance = function() {
                allianceResource.getDetail({},
                    function (data) {
                        ctrl.alliance = data;
                        if (ctrl.alliance.logoImg != null) {
                            ctrl.alliance.logoImg = ctrl.alliance.logoImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                        }
                    })
            }, function (err) {
                errorHandler.handle(err);
            };

        }]
    );
})();
