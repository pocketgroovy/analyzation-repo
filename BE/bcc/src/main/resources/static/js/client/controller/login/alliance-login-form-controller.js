(function () {
    'use strict';

    var app = angular.module('BijinApp');
    // HBLAB 20210414 Get alliance resource
    app.controller('AllianceLoginFormController', ['$scope', 'blockUI', '$window', '$modal', 'allianceResource',
        function ($scope, blockUI, $window, $modal, allianceResource) {
            var ctrl = this;
            ctrl.alliance = null;
            ctrl.agreementLinkUrl = 'https://guide.cloudcasting.jp/terms/';
            ctrl.agreementLinkText = 'クラウドキャスティング利用規約'; //Default text

            ctrl.init = function (subdomain){
                // HBLAB 20210414 Get alliance detail
                allianceResource.getDetail({},
                    function (data) {
                        ctrl.alliance = data;
                        if (ctrl.alliance.agreementLinkUrl) {
                            ctrl.agreementLinkUrl = ctrl.alliance.agreementLinkUrl;
                        }
                        if (ctrl.alliance.agreementLinkText) {
                            ctrl.agreementLinkText = ctrl.alliance.agreementLinkText;
                        }
                    }
                );
                if(subdomain == "miha") {
                    if (localStorage.getItem("alliance_miha_terms") == "true") {
    
                    } else {
        
                        let modal = $modal.open({
                            templateUrl: 'terms_modal',
                            controller: 'TermsModalController as ctrl',
                            size: 'lg',
                            backdrop: 'static'
                        });
        
                        modal.result.then(function () {
                            localStorage.setItem("alliance_miha_terms", true);
                        }, function () {
                            $window.location.href = "/";
                        })
            
                    }    
                }
                if(subdomain == "miha-travel") {
                    if (localStorage.getItem("alliance_miha-travel_terms") == "true") {
    
                    } else {
        
                        let modal = $modal.open({
                            templateUrl: 'miha_travel_terms_modal',
                            controller: 'TermsModalController as ctrl',
                            size: 'lg',
                            backdrop: 'static'
                        });
        
                        modal.result.then(function () {
                            localStorage.setItem("alliance_miha-travel_terms", true);
                        }, function () {
                            $window.location.href = "/";
                        })
            
                    }    
                }
            }

            ctrl.click = function () {
                var form = document.getElementById("login-form");
                form.addEventListener('submit', function (evt) {
                    blockUI.start();
                    var submit = document.getElementById('btn__login');
                    submit.disabled = true;
                }, false);
            }

            ctrl.clickLogin = function () {
                console.log('ok')
            }
        }
    ]);
})();