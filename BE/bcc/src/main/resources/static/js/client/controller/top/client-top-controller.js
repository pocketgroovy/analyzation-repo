(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientTopPageController', ['$localStorage','$scope', '$modal', '$q', 'errorHandler', '$rootScope', '$window', '$location', '$timeout', 'clientOfferTypeValueResource', 'jobPrefectureUtil', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'genderValue', 'prefectureValue', 'recommendCastResource', 'modelLikeResource', 'bootstrapModal', 'searchCastGenreValue', 'costUtilService', 'modelSearchResource', 'clientResource',
        function($localStorage, $scope, $modal, $q, errorHandler, $rootScope, $window, $location, $timeout, clientOfferTypeValueResource, jobPrefectureUtil, jobStatusDisplayValue, jobStatusGuideTextValue, genderValue, prefectureValue, recommendCastResource, modelLikeResource, bootstrapModal, searchCastGenreValue, costUtilService, modelSearchResource, clientResource) {
            var ctrl = this;

            $scope.$storage = $localStorage;

            ctrl.genderValue = genderValue;
            ctrl.prefectureValue = prefectureValue;
            ctrl.searchCastGenre = searchCastGenreValue;

            ctrl.all = {};
            ctrl.tagIds = [];
            ctrl.searchType = 1;
            ctrl.total = 0;

            ctrl.init = function(job, cast, page, clientCarousel){
                ctrl.job = job;
                ctrl.cast = cast;
                ctrl.page = page;
                ctrl.clientCarousel = clientCarousel;
                ctrl.matchingCommissionCost = 10000;

                // slickの実行
                ctrl.slick();
            };

            ctrl.slick = function () {

                // slick表示
                $timeout(function () {
                    $('.lp-home-slider').slick({
                        asNavFor:'.lp-home-thumbnail',
                        arrows: true,
                        autoplay: true,
                        dots: true,
                        centerMode: true,
                        centerPadding: '18%',
                        prevArrow: '<a class="slick-prev" href="#"></a>',
                        nextArrow: '<a class="slick-next" href="#"></a>',
                        variableWidth: true,
                        // focusOnSelect: true,
                        responsive: [
                            {
                                breakpoint: 1200,
                                settings: {
                                    asNavFor:'.lp-home-thumbnail',
                                    arrows: true,
                                    autoplay: true,
                                    dots: true,
                                    centerMode: true,
                                    centerPadding: '18%',
                                    prevArrow: '<a class="slick-prev" href="#"></a>',
                                    nextArrow: '<a class="slick-next" href="#"></a>',
                                    variableWidth: false,
                                }
                            },
                            {
                                breakpoint: 768,
                                settings: {
                                    slidesToShow: 1,
                                    autoplay: true,
                                    dots: true,
                                    centerPadding: '0',
                                    variableWidth: false,
                                    prevArrow: '<a class="slick-prev-sp" href="#"></a>',
                                    nextArrow: '<a class="slick-next-sp" href="#"></a>',
                                }
                            }
                        ]
                    });
                    $('.lp-home-thumbnail').slick({
                        asNavFor:'.lp-home-slider',
                        focusOnSelect: true,
                        arrows: false,
                        slidesToShow: ctrl.clientCarousel.bannerImg,
                        default:false,
                        accessibility: true,
                    });
                });
            }

            // hblab add 01/04/2021
            var offerTypeValue = {};
            clientOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            //進行中のオファー 案件タイプ編集
            ctrl.projectType = function (offerType, workPrefectureId) {
                var text = "";
                // オファータイプ
                if (offerType) {
                    text = offerTypeValue[offerType];
                }
                // 稼働都道府県
                if (workPrefectureId) {
                    if (text.length > 0) {
                        text += "・";
                    }
                    text += jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                }
                return text;
            }

            //進行中のオファー ガイドテキスト表示
            ctrl.addJobGuideText = function(job) {
                var guideText = jobStatusGuideTextValue[job.jobStatusCode];
                if (guideText.length > 0) {
                    job.guideText = guideText;
                }
            }

            //進行中のオファー 案件ステータス表示
            ctrl.addJobStatusText = function(job, index) {
                var statusArea = document.getElementById('jobStatus_' + index);
                var statusElem = angular.element(statusArea);

                if (job.jobType == 0) {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'top-offer__status top-offer__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
                        // 取下げ / 否認
                        statusElem.attr('class', 'top-offer__status top-offer__status--gray');
                    } else {
                        // 進行中の募集
                        statusElem.attr('class', 'top-offer__status top-offer__status--recruitment');
                    }
                } else {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'top-offer__status top-offer__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 13 || job.jobStatusCode == 14 || job.jobStatusCode == 11) {
                        // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
                        statusElem.attr('class', 'top-offer__status top-offer__status--gray');
                    } else {
                        // 進行中の指名
                        statusElem.attr('class', 'top-offer__status top-offer__status--nomination');
                    }
                }
                return jobStatusDisplayValue[job.jobStatusCode];

            }

            //進行中のオファー ステータスバー表示
            var now = new Date();
            ctrl.setStatusBarImg = function(job) {
                // 下書き / 事務局取下げ / 事務局否認 / 完了 / 不成立（キャスト） / 不成立（回答期限）
                if (job.jobStatusCode == 1 || job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11 || job.jobStatusCode == 13 || job.jobStatusCode == 14) {
                    return "status copy 10.png";
                } else {
                    if (job.jobType == 0) {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 8.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 6.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 4.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 2.png";
                        }
                    } else {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 17.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 15.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 13.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 11.png";
                        }
                    }
                }
            }

            //進行中のオファー 案件詳細画面遷移
            ctrl.openOfferDetailPage = function(displayType, job) {
                if (displayType == 1) {
                    $scope.$storage.displayDetailMode = 1;
                } else {
                    $scope.$storage.displayDetailMode = 0;
                }
                $timeout(function(){
                    $window.location.pathname = 'client/job/' + job.jobToken;
                },500)
            };

            // 料金シミュレーション システム利用料 算出
            $scope.$watch('ctrl.appearanceFee', function (newValue, oldValue) {
                if (newValue != null) {
                    var appearanceFee = newValue;

                    if (appearanceFee < 100000) {
                        ctrl.matchingCommissionCost = 10000;
                    } else {
                        ctrl.matchingCommissionCost = Math.floor(appearanceFee * 0.1);
                    }
                } else {
                    ctrl.matchingCommissionCost = 10000;
                }
            });

            // 料金シミュレーション 合計金額 算出
            $scope.$watchGroup(['ctrl.appearanceFee', 'ctrl.applicantCount'], function (newValue, oldValue) {
                if (newValue[0] != null && newValue[1] != null) {
                    var appearanceFee = newValue[0];
                    var applicantCount = newValue[1];
                    var matchingCommissionCost = ctrl.matchingCommissionCost;

                    ctrl.result = (appearanceFee * applicantCount) + (matchingCommissionCost * applicantCount);
                } else {
                    ctrl.result = null;
                }
            });

            ctrl.pageChange = function(path){
                $localStorage.$reset();
                $window.location.pathname = path;
            };

            ctrl.openProfilePage = function(path){
                var domain = window.location.hostname;
                if(domain == "localhost")domain += ":8080";
                ctrl.castBijinProfile = window.location.protocol + "//" + domain + path;
                $window.open(ctrl.castBijinProfile,"_blank");
            };

            // キャンペーンモーダル表示
            ctrl.openCampaign = function() {
                $modal.open({
                    templateUrl: 'campaign',
                    controller: 'ClientTopCampaignModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        cast : function() {
                            return angular.copy(ctrl.cast);
                        }
                    }
                });
            }

            //Walkthrough表示
            ctrl.openWalkthrough = function() {
                $modal.open({
                    templateUrl: 'walkthrough',
                    controller: 'ClientWalkthroughController as ctrl',
                    size: 'lg'
                });
            }

            ctrl.recommendCasts;
            ctrl.page;
            //production経由のclient用おすすめキャスト取得
            ctrl.getRecommendCasts = function() {
            	recommendCastResource.getPage({
                    number: ctrl.page.number + 1,
                    size: ctrl.page.size
                }, function (data) {
                    ctrl.page = data;
                    for (var i = 0; i < data.content.length; i++) {
                    	ctrl.recommendCasts.push(data.content[i]);
                    }
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            //おすすめキャスト 選択制御
            //選択中モデル用の配列
            ctrl.checkBoxModelId = [];
            ctrl.checkBoxModelImage = {};
            ctrl.checkedProfileCode = [];
            ctrl.castChecked = false;
            //チェックされたモデル数
            ctrl.checkBoxCheckedCount = function(modelId, bmsImageHash, profileCode){
                ctrl.clickCheckBox(ctrl.checkBoxModelId, modelId, bmsImageHash, profileCode);
                ctrl.checkBoxChecked = ctrl.checkBoxModelId.length;
                if (ctrl.checkBoxChecked > 10) {
                    bootstrapModal.alert('指名オファーを一度に送れる人数は最大10名までです。');
                    ctrl.checkBoxCheckedCount(modelId, bmsImageHash, profileCode);
                }
                if(ctrl.checkBoxChecked > 0){
                    ctrl.castChecked = true;
                }else{
                    ctrl.castChecked = false;
                }
            }

            //チェックボックスクリック時
            ctrl.clickCheckBox = function(checkBoxValueList, value, bmsImageHash, profileCode){
                var castIndex = document.getElementById('cast_'+value);
                var castElem = angular.element(castIndex);
                var castCheckIndex = document.getElementById('castcheck_'+value);
                var checkElem = angular.element(castCheckIndex);
                if(checkBoxValueList.indexOf(value) >= 0){
                    checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1);
                    delete ctrl.checkBoxModelImage[value];
                    ctrl.checkedProfileCode.splice(ctrl.checkedProfileCode.indexOf(profileCode), 1);
                    if (ctrl.listForm == 0) {
                        castElem.removeClass('selected');
                        checkElem.prop("checked", false);
                    } else {
                        castElem.removeClass('select');
                        checkElem.prop("checked", false);
                    }
                }else{
                    checkBoxValueList.push(value);
                    ctrl.addList(ctrl.checkBoxModelImage, bmsImageHash, value);
                    ctrl.checkedProfileCode.push(profileCode);
                    if (ctrl.listForm == 0) {
                        castElem.addClass('selected');
                        checkElem.prop("checked", true);
                    } else {
                        castElem.addClass('select');
                        checkElem.prop("checked", true);
                    }
                }
            }

            ctrl.addList = function(checkBoxValueList, value, key){
                checkBoxValueList[key] = value;
            }

            //お気に入り追加ボタンクリック時
            ctrl.modelLikeClick = function (modelId) {
                var modelIds = [];
                modelIds.push(modelId);
                ctrl.addModelLike(modelIds,1);
            }

            //お気に入り更新
            ctrl.addModelLike = function (modelIds,statusValue) {
                modelLikeResource.update({
                    modelIds: modelIds,
                     status: statusValue
                }, function (data) {
                     bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
                }, function (err) {
                     errorHandler.handle(err);
                });
            }

            //依頼するボタンクリック
            ctrl.offerClick = function (modelProfileCode) {
                $timeout(function() {
                    $window.location.href = '/client/cast-offer?casts=' + modelProfileCode;
                },500);
            }

            //一括依頼ボタンをクリック
            ctrl.changeOfferCreatePage = function() {
                if(10 >= ctrl.checkBoxModelId.length){
                    var casts = ctrl.checkedProfileCode.join(',');
                    $timeout(function() {
                    	$window.location.href = '/client/cast-offer?casts=' + casts;
                    },500);
                }else{
                    bootstrapModal.alert('指名オファーを一度に送れる人数は最大10名までです。');
                }
            }

            //公開プロフィール表示
            ctrl.openProfilePage = function(path,profileCode){
                var domain = window.location.hostname;
                if(domain == "localhost")domain += ":8080";
                ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
                $window.open(ctrl.castBijinProfile,"_blank");
            }

            /**
             * 料金シミュレーション システム利用料 算出
             */
            $scope.$watch('ctrl.appearanceFee', function (newValue, oldValue) {
                ctrl.matchingCommissionCost = costUtilService.calcSystemCost(newValue);
            });

            /**
             * 料金シミュレーション 合計金額 算出
             */
            $scope.$watchGroup(['ctrl.appearanceFee', 'ctrl.applicantCount'], function (newValue, oldValue) {
                if (newValue[0] != null && newValue[1] != null) {
                    let appearanceFee = newValue[0];
                    let applicantCount = newValue[1];
                    let matchingCommissionCost = ctrl.matchingCommissionCost;

                    ctrl.result = (appearanceFee * applicantCount) + (matchingCommissionCost * applicantCount);
                } else {
                    ctrl.result = null;
                }
            });

            /**
             * ALLクリック時の挙動
             * @param genreId
             */
            ctrl.clickAll = function(genreId) {
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                if (ctrl.all[genreId]) {
                    // 既にallフラグが立ってる場合は、全てのタグを排除してフラグを折る
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        ctrl.tagIds.splice(index, 1);
                    });
                } else {
                    // allフラグがたっていない場合は入れ込む
                    tags.forEach(tag => {
                        let index = ctrl.tagIds.indexOf(tag.id);
                        if (index < 0) {
                            ctrl.tagIds.push(tag.id);
                        }
                    });
                }
                ctrl.all[genreId] = !ctrl.all[genreId];

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * タグをクリック
             * @param tagId
             */
            ctrl.clickTag = function(genreId, tagId) {
                let index = ctrl.tagIds.indexOf(tagId);
                if (index >= 0) {
                    ctrl.tagIds.splice(index, 1);
                } else {
                    ctrl.tagIds.push(tagId);
                }

                // ジャンルallを満たしているか
                let all = true;
                let tags = ctrl.searchCastGenre[genreId].hasGenre;
                tags.forEach(tag => {
                    let i = ctrl.tagIds.indexOf(tag.id);
                    if (i < 0) {
                        all = false;
                    }
                });
                ctrl.all[genreId] = all;

                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * 検索方法を変更した場合にも検索をリクエスト
             *
             * @param searchType
             */
            ctrl.selectSearchType = function() {
                // 件数出す為にバックエンドへリクエスト
                if (ctrl.tagIds.length > 0) {
                    ctrl.searchModelsByTag();
                } else {
                    ctrl.total = 0;
                }
            }

            /**
             * 検索リクエスト
             */
            ctrl.searchModelsByTag = function () {

                modelSearchResource.getPage({
                    pageNumber: 0,
                    pageSize: 2,
                    typeId: 0,
                    word: "",
                    minHeight: 0,
                    maxHeight: 0,
                    minAge: 0,
                    maxAge: 0,
                    averageEvaluation: 0,
                    appointments: 0,
                    isYoutubeUrl: false,
                    currentPrefectureId: "",
                    occupation: "",
                    performance: "",
                    bornPrefectureId: "",
                    genreTagName: "",
                    sortColumn: 'priority',
                    order: "desc",
                    gender: "",
                    referencePrice: "",
                    minReferencePrice: 0,
                    maxReferencePrice: 0,
                    searchType: ctrl.searchType,
                    tags: ctrl.tagIds.length > 0 ? ctrl.tagIds : ""
                }, function (data) {
                    ctrl.total = data.totalElements;
                }, function (err) {
                    //errorHandler.handle(err);
                    console.log(err);
                });
            };

            /**
             * タグ検索
             */
            ctrl.searchByTags = function() {

                // パラメーター化
                let param = '';
                ctrl.tagIds.forEach(function(tagId) {
                    param += '&tags=' + tagId;
                });
                let requestUri = '/client/cast/search?search=' + encodeURI(ctrl.searchType) + param;
                $window.location.href = requestUri;
            }

            /**
             * 目的別検索モーダル
             */
            ctrl.openSearchTarget = function(type) {
                $modal.open({
                    templateUrl: 'purpose',
                    controller: 'ClientSearchByPurposeController as ctrl',
                    size: 'top-purpose',
                    resolve: {
                        type : function() {
                            return angular.copy(type);
                        }
                    }
                });
            }

            // youtube_modal
            ctrl.youtubeModal = function () {
                $modal.open({
                    templateUrl: 'youtube_modal',
                    controller: function ($scope, $modalInstance) {
                        $scope.ok = function () {
                            $modalInstance.close();
                        };

                        $scope.close = function () {
                            $modalInstance.dismiss();
                        };
                    },
                    size: 'lg'
                })
            }


        }
    ]);
})();