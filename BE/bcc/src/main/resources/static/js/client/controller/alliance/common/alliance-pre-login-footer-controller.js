(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceClientPreLoginFooterController',['allianceResource',
        function(allianceResource) {

            var ctrl = this;
            ctrl.agreementLinkUrl = 'https://guide.cloudcasting.jp/terms/';
            ctrl.agreementLinkText = '利用規約'; //Default

            /**
             * Alliance resource
             */
            this.getAlliance = function() {
                allianceResource.getDetail({},
                    function (data) {
                        ctrl.alliance = data;
                        if (data.agreementLinkUrl) {
                            ctrl.agreementLinkUrl = data.agreementLinkUrl;
                        }
                        if (data.agreementLinkText) {
                            ctrl.agreementLinkText = data.agreementLinkText;
                        }
                    })
            }, function (err) {
                errorHandler.handle(err);
            };

        }]
    );
})();
