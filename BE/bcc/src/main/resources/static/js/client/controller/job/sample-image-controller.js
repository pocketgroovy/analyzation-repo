(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SampleImageController',
        ['$scope', 'jobPastOfferResource', '$modalInstance', 'errorHandler', '$timeout', '$modal', 'bootstrapModal', '$q', '$window', 'client', 'modelIds', 'clientOfferTypeValueResource', 'approvalStatus',
            function ($scope, jobPastOfferResource, $modalInstance, errorHandler, $timeout, $modal, bootstrapModal, $q, $window, client, modelIds, clientOfferTypeValueResource, approvalStatus) {
                var ctrl = this;
                ctrl.client = client.client;
                ctrl.accountCreated = client.accountCreated == null ? '2016' : client.accountCreated;
                ctrl.kind = client.kind;
                ctrl.data = {
                    image: null,
                    check: false
                };

                ctrl.searchCondition = null;
                ctrl.search = {
                    column: 1
                }

                //検索種別
                ctrl.sampleImage = {
                    0: 'sample/1.jpg',
                    1: 'sample/4.jpg',
                    2: 'sample/2.jpg',
                    3: 'sample/5.jpg',
                    4: 'sample/3.jpg',
                    5: 'sample-img-sns.png',
                    6: 'sample-img-writing.png',
                    7: 'sample-img-zoom.png'
                };

                ctrl.page = {
                    number: 0,
                    size: 10,
                    totalElements: -1
                }

                // 閉じる
                ctrl.close = function () {
                    ctrl.data = {
                        image: null,
                        check: true
                    }
                    $modalInstance.close(ctrl.data);
                }
                ctrl.image = 0;

                ctrl.ok = function (index) {
                    (async function () {

                        ctrl.pathImg = document.location.origin + '/images/client/' + ctrl.sampleImage[index];

                        let response = await fetch(ctrl.pathImg);
                        let data = await response.blob();

                        ctrl.file = new File([data], ctrl.sampleImage[index], {
                            type: "image/jpeg",
                        });
                        Object.defineProperty(ctrl.file, 'link', {
                            value: ctrl.pathImg,
                            writable: false
                        })
                        Object.defineProperty(ctrl.file, 'linkWithoutLocationOrigin', {
                            value: 'images/client/' + ctrl.sampleImage[index],
                            writable: false
                        })
                        ctrl.data = {
                            image: ctrl.file,
                            check: false
                        }
                        $modalInstance.close(ctrl.data);
                    })();
                }
            }
        ]);
})();