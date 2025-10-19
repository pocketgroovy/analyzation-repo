(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobTemplateController',
        ['$scope', '$modalInstance', 'errorHandler', '$timeout', '$modal', 'bootstrapModal', '$window', 'templates', 'jobTemplateResource', 'kind', 'modelIds', 'clientOfferTypeValueResource', 'listOfferType',
            function ($scope, $modalInstance, errorHandler, $timeout, $modal, bootstrapModal, $window, templates, jobTemplateResource, kind, modelIds, clientOfferTypeValueResource, listOfferType) {
                var ctrl = this;
                ctrl.templates = templates;
                ctrl.kind = kind;
                ctrl.modelIds = modelIds;
                ctrl.filter = "";
                ctrl.listOfferType = listOfferType;
                // hblab add 01/04/2021
                var offerType = {};
                ctrl.offerTypes = null;
                clientOfferTypeValueResource.query({}, function (response) {
                    ctrl.offerTypes = response;
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                // end hblab add 01/04/2021
                ctrl.offerTypeLabel = function(index) {
                    return offerType[index];
                }

                ctrl.copy = function (id) {
                    jobTemplateResource.copy({id: id, kind: ctrl.kind, modelIds: ctrl.modelIds},
                        function (data) {
                            bootstrapModal.alert('案件が下書き保存されました。<br/><div style="color:#ff0000; line-height:4.5em;text-align:center;">下書き保持期間は90日です。</div>').result.then(function () {
                                ctrl.job = data;
                                if (ctrl.kind == 0) {
                                    $window.location.href = '/client/recruitment/' + ctrl.job.jobToken + '?mode=edit';
                                } else if(ctrl.kind == 1) {
                                    $window.location.href = '/client/cast-offer/1/' + ctrl.job.jobToken;
                                }
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                    );    
                }

                // テンプレート
                ctrl.openTemplateDetail = function (template) {
                    $modal.open({
                        templateUrl: 'template_detail_modal',
                        controller: 'JobTemplateDetailController as ctrl',
                        size: 'lg',
                        resolve: {
							template: function () {
								return template;
                            }
                        }
                    })
                }

                // 条件
                ctrl.filterSearch = function () {
                    jobTemplateResource.getList({f: ctrl.filter}, function (data) {
                        ctrl.templates = data;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                // 閉じる
                ctrl.close = function () {
                    $modalInstance.close();
                }
            }
        ]);
})();