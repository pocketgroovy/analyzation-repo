(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientHeaderController',["$scope", "$modal", "$rootScope", "$window", 'castCategoryGenreValue', 'clientResource',
        function($scope, $modal, $rootScope, $window, castCategoryGenreValue, clientResource) {

            var ctrl = this;
            this.openClientMenu = false;
            this.castCategoryGenre = castCategoryGenreValue;

            /**
             * キーワードサーチ
             * @param keyword
             */

            this.redirectLink = function(link) {
                var linkHref = $window.location.pathname;
                var param = $window.location.search;
                if(linkHref === "/client/cast-offer" || linkHref.includes("/client/cast-offer/2/") || linkHref.includes("/client/cast-offer/1/")
                || linkHref.includes("/client/cast-offer/3/") || linkHref === "/client/recruitment/"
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
                if(isLogin && linkHref === ("/client/cast-offer") || isLogin && linkHref.includes("/client/cast-offer/1/")
                || isLogin && linkHref === ("/client/cast-offer/2/")
                || isLogin && linkHref.includes("/client/cast-offer/3/") || isLogin && linkHref === ("/client/recruitment/")
                || isLogin && linkHref.includes("/client/recruitment/1/") || isLogin && linkHref.includes("/client/recruitment/2/")
                || ($window.location.href.includes("/client/recruitment/") && param === "?mode=edit")
                || isLogin && linkHref.includes("/client/recruitment/3/")) {
                    $modal.open({
                        templateUrl: 'redirect_confirm_modal',
                        controller: function ($scope, $modalInstance) {
                            $scope.ok = function () {
                                // キーワード検索フォームに値が入力されているか判定
                                var path = "";
                                    path = "/client/cast/search";
                                if (ctrl.word != "" && ctrl.word !== void 0) {
                                    if (isLogin) {
                                        path = path + "?word=" + ctrl.word;
                                    } else {
                                        path = path + "?keyword=" + ctrl.word;
                                    }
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
                    if (isLogin) {
                        path = "/client/cast/search";
                    } else {
                        path = "/client/home/search";
                    }
                    if (this.keyword != "" && this.keyword !== void 0) {
                        if (isLogin) {
                            path = path + "?word=" + this.keyword;
                        } else {
                            path = path + "?keyword=" + this.keyword;
                        }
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

        }]
    );
})();
