(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceClientFooterController',["$scope", "$rootScope", "$window", 'castCategoryGenreValue', 'allianceResource',
        function($scope, $rootScope, $window, castCategoryGenreValue, allianceResource) {

            var ctrl = this;
            // HBLAB 20210414 Default term of service url
            ctrl.agreementLinkUrl = 'https://guide.cloudcasting.jp/terms/';
            ctrl.agreementLinkText = '利用規約'; //Default

            this.castCategoryGenre = castCategoryGenreValue;

            /**
             * Alliance取得
             */
            this.getAlliance = function() {
                allianceResource.getDetail({},
                    function (data) {
                        ctrl.alliance = data;
                        // HBLAB 20210414 change term of service url
                        if (data.agreementLinkUrl) {
                            ctrl.agreementLinkUrl = data.agreementLinkUrl;
                        }
                        if (data.agreementLinkText) {
                            ctrl.agreementLinkText = data.agreementLinkText;
                        }
                        //clear cache in cloudfront when change image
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
